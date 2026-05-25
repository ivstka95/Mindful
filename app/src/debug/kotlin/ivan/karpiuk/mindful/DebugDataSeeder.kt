package ivan.karpiuk.mindful

import ivan.karpiuk.mindful.domain.model.AppLimit
import ivan.karpiuk.mindful.domain.model.DayKey
import ivan.karpiuk.mindful.domain.repository.LimitsRepository
import ivan.karpiuk.mindful.domain.repository.SettingsRepository
import ivan.karpiuk.mindful.domain.repository.UsageRepository
import timber.log.Timber
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes

class DebugDataSeeder
    @Inject
    constructor(
        private val limitsRepository: LimitsRepository,
        private val usageRepository: UsageRepository,
        private val settingsRepository: SettingsRepository,
        private val clock: Clock,
    ) {
        suspend fun seed() {
            // Idempotent: skip if already seeded so manual developer changes survive restarts.
            if (limitsRepository.getLimit("com.instagram.android") != null) {
                Timber.d("Debug data already seeded, skipping")
                return
            }
            val today = DayKey.today(clock)
            limitsRepository.setLimit(AppLimit("com.instagram.android", 1.minutes))
            usageRepository.recordUsage("com.instagram.android", today, 2.minutes)
            settingsRepository.setStrictModeEnabled(true)
            Timber.d("Debug data seeded: Instagram blocked, strict mode on")
        }
    }
