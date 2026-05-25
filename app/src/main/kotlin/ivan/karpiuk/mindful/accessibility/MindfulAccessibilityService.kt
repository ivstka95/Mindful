package ivan.karpiuk.mindful.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.ActivityNotFoundException
import android.view.accessibility.AccessibilityEvent
import dagger.hilt.android.AndroidEntryPoint
import ivan.karpiuk.mindful.blocking.BlockOverlayActivity
import ivan.karpiuk.mindful.blocking.OverlayController
import ivan.karpiuk.mindful.domain.model.BlockingCommand
import ivan.karpiuk.mindful.domain.usecase.BlockingStateMachine
import ivan.karpiuk.mindful.domain.usecase.ConsumeUsageUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import kotlin.time.Clock

@AndroidEntryPoint
class MindfulAccessibilityService : AccessibilityService() {
    @Inject lateinit var blockingStateMachine: BlockingStateMachine

    @Inject lateinit var consumeUsage: ConsumeUsageUseCase

    @Inject lateinit var clock: Clock

    @Inject lateinit var overlayController: OverlayController

    // limitedParallelism(1) serializes every coroutine launched in this scope so that
    // the dedup check, usage write, and state mutation below form an atomic sequence
    // even when AccessibilityEvents arrive in rapid bursts.
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val serviceScope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.Default.limitedParallelism(1),
        )
    private lateinit var packageFilter: PackageFilter
    private lateinit var processor: ServiceEventProcessor

    override fun onServiceConnected() {
        super.onServiceConnected()
        packageFilter = PackageFilter(applicationContext.packageName)
        processor = ServiceEventProcessor(blockingStateMachine, consumeUsage, clock, overlayController)
        Timber.d("MindfulAccessibilityService connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (!::processor.isInitialized) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        if (packageFilter.shouldIgnore(packageName)) {
            // Launcher events clear stale tracking so the next blocked-app event
            // is not suppressed by the dedup check (two-tap bypass fix).
            // SystemUI/android events are intentionally excluded — resetting on
            // transient system overlays would re-trigger the overlay when the
            // blocked app regains focus after e.g. a notification shade swipe.
            if (packageFilter.isLauncher(packageName)) {
                serviceScope.launch { processor.reset() }
            }
            return
        }

        serviceScope.launch {
            val command = processor.processEvent(packageName) ?: return@launch
            withContext(Dispatchers.Main) {
                handleCommand(command)
            }
        }
    }

    override fun onInterrupt() {
        serviceScope.launch {
            if (!::processor.isInitialized) return@launch
            overlayController.requestDismiss()
            processor.reset()
        }
        Timber.d("MindfulAccessibilityService interrupted")
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun handleCommand(command: BlockingCommand) {
        when (command) {
            is BlockingCommand.ShowOverlay -> {
                try {
                    startActivity(
                        BlockOverlayActivity.createIntent(
                            context = this,
                            packageName = command.packageName,
                            reason = command.reason,
                        ),
                    )
                } catch (e: ActivityNotFoundException) {
                    Timber.e(e, "BlockOverlayActivity not found")
                } catch (e: SecurityException) {
                    Timber.e(e, "Not allowed to start BlockOverlayActivity")
                } catch (e: android.view.WindowManager.BadTokenException) {
                    Timber.e(e, "Bad window token starting BlockOverlayActivity")
                }
            }
            BlockingCommand.DoNothing,
            BlockingCommand.DismissOverlay,
            -> Unit
        }
    }
}
