package ivan.karpiuk.mindful

import javax.inject.Inject

class DebugDataSeeder
    @Inject
    constructor() {
        @Suppress("RedundantSuspendModifier")
        suspend fun seed(): Unit = Unit
    }
