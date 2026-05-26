package ivan.karpiuk.mindful.domain.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    suspend fun isPremium(): Boolean

    suspend fun isStrictModeEnabled(): Boolean

    suspend fun setStrictModeEnabled(enabled: Boolean)

    fun observeStrictMode(): Flow<Boolean>

    fun getFreeTierMaxApps(): Int

    suspend fun hasCompletedOnboarding(): Boolean

    suspend fun setOnboardingCompleted()
}
