package ivan.karpiuk.mindful.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.ActivityNotFoundException
import android.view.accessibility.AccessibilityEvent
import dagger.hilt.android.AndroidEntryPoint
import ivan.karpiuk.mindful.blocking.BlockOverlayActivity
import ivan.karpiuk.mindful.domain.model.BlockingCommand
import ivan.karpiuk.mindful.domain.usecase.BlockingStateMachine
import ivan.karpiuk.mindful.domain.usecase.ConsumeUsageUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.Instant

@AndroidEntryPoint
class MindfulAccessibilityService : AccessibilityService() {
    @Inject lateinit var blockingStateMachine: BlockingStateMachine

    @Inject lateinit var consumeUsage: ConsumeUsageUseCase

    // limitedParallelism(1) serializes every coroutine launched in this scope so that
    // the dedup check, usage write, and state mutation below form an atomic sequence
    // even when AccessibilityEvents arrive in rapid bursts.
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private val serviceScope =
        CoroutineScope(
            SupervisorJob() + Dispatchers.Default.limitedParallelism(1),
        )
    private lateinit var packageFilter: PackageFilter

    private var foregroundPackage: String? = null
    private var foregroundSince: Instant? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        packageFilter = PackageFilter(applicationContext.packageName)
        Timber.d("MindfulAccessibilityService connected")
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (!::packageFilter.isInitialized) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        if (packageFilter.shouldIgnore(packageName)) return

        serviceScope.launch {
            // Authoritative dedup inside the serialized scope so that two rapid events
            // with the same packageName cannot both pass the check before either has
            // written back.
            if (packageName == foregroundPackage) return@launch

            val now = Clock.System.now()

            val previous = foregroundPackage
            val elapsed = calculateElapsed(foregroundSince, now)
            if (previous != null && elapsed != null) {
                try {
                    consumeUsage(previous, elapsed)
                } catch (e: CancellationException) {
                    throw e
                } catch (
                    @Suppress("TooGenericExceptionCaught") e: Exception,
                ) {
                    // A single failed Room/DataStore write must not stop the service from
                    // processing the next event.
                    Timber.e(e, "Failed to record usage for %s", previous)
                }
            }

            foregroundPackage = packageName
            foregroundSince = now

            val command = blockingStateMachine.onAppForegrounded(packageName)

            withContext(Dispatchers.Main) {
                handleCommand(command)
            }
        }
    }

    override fun onInterrupt() {
        // Route the reset through serviceScope so it serializes with any in-flight
        // event processing; otherwise a coroutine past its suspension point would
        // overwrite the null with stale package/since values.
        serviceScope.launch {
            foregroundPackage = null
            foregroundSince = null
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
                }
            }
            BlockingCommand.DoNothing,
            BlockingCommand.DismissOverlay,
            -> Unit
        }
    }
}
