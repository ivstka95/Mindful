package ivan.karpiuk.mindful.applimits.testing

import ivan.karpiuk.mindful.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeSettingsRepository : SettingsRepository {
    var isPremiumValue = false

    private val strictModeState = MutableStateFlow(false)
    var isStrictModeValue: Boolean
        get() = strictModeState.value
        set(value) {
            strictModeState.value = value
        }

    @JvmField
    var freeTierMaxApps = 3

    var onboardingCompleted = false

    override suspend fun isPremium(): Boolean = isPremiumValue

    override suspend fun isStrictModeEnabled(): Boolean = strictModeState.value

    override suspend fun setStrictModeEnabled(enabled: Boolean) {
        strictModeState.value = enabled
    }

    override fun observeStrictMode(): Flow<Boolean> = strictModeState.asStateFlow()

    override fun getFreeTierMaxApps(): Int = freeTierMaxApps

    override suspend fun hasCompletedOnboarding(): Boolean = onboardingCompleted

    override suspend fun setOnboardingCompleted() {
        onboardingCompleted = true
    }
}
