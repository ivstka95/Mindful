package ivan.karpiuk.mindful.accessibility

import ivan.karpiuk.mindful.blocking.OverlayController
import ivan.karpiuk.mindful.domain.model.BlockingCommand
import ivan.karpiuk.mindful.domain.usecase.BlockingStateMachine
import ivan.karpiuk.mindful.domain.usecase.ConsumeUsageUseCase
import kotlinx.coroutines.CancellationException
import timber.log.Timber
import kotlin.time.Clock
import kotlin.time.Instant

class ServiceEventProcessor(
    private val blockingStateMachine: BlockingStateMachine,
    private val consumeUsage: ConsumeUsageUseCase,
    private val clock: Clock,
    private val overlayController: OverlayController,
) {
    var foregroundPackage: String? = null
        private set
    private var foregroundSince: Instant? = null

    // Returns the BlockingCommand for the new foreground app, or null if the event
    // was a duplicate (same package already foregrounded).
    suspend fun processEvent(packageName: String): BlockingCommand? {
        if (packageName == foregroundPackage) return null

        val now = clock.now()
        val previous = foregroundPackage
        val elapsed = calculateElapsed(foregroundSince, now)

        // Write state BEFORE the first suspend so concurrent events inside the
        // serialized scope see the updated package and return null immediately.
        foregroundPackage = packageName
        foregroundSince = now

        if (previous != null && elapsed != null) {
            try {
                consumeUsage(previous, elapsed)
            } catch (e: CancellationException) {
                throw e
            } catch (
                @Suppress("TooGenericExceptionCaught") e: Exception,
            ) {
                Timber.e(e, "Failed to record usage for %s", previous)
            }
        }

        if (previous != null) {
            // Dismiss any active overlay for the previous blocked app, then update state.
            overlayController.requestDismiss()
            blockingStateMachine.onAppBackgrounded()
        }

        return blockingStateMachine.onAppForegrounded(packageName)
    }

    fun reset() {
        foregroundPackage = null
        foregroundSince = null
    }
}
