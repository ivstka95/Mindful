package ivan.karpiuk.mindful.blocking

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import javax.inject.Inject
import javax.inject.Singleton

// Channel(CONFLATED) gives consume-once semantics:
// - requestDismiss() while no collector is active buffers the signal
// - the next collector (e.g. BlockOverlayActivity returning to STARTED) receives it exactly once
// - a new overlay instance that starts after the value is consumed does not see a stale dismiss
@Singleton
class OverlayController
    @Inject
    constructor() {
        private val _dismiss = Channel<Unit>(capacity = Channel.CONFLATED)
        val dismiss: Flow<Unit> = _dismiss.receiveAsFlow()

        fun requestDismiss() {
            _dismiss.trySend(Unit)
        }
    }
