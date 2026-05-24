package ivan.karpiuk.mindful.blocking

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OverlayController
    @Inject
    constructor() {
        private val _dismiss = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        val dismiss: SharedFlow<Unit> = _dismiss.asSharedFlow()

        fun requestDismiss() {
            _dismiss.tryEmit(Unit)
        }
    }
