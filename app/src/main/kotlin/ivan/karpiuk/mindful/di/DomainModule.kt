package ivan.karpiuk.mindful.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import ivan.karpiuk.mindful.domain.repository.LimitsRepository
import ivan.karpiuk.mindful.domain.repository.SettingsRepository
import ivan.karpiuk.mindful.domain.repository.UsageRepository
import ivan.karpiuk.mindful.domain.usecase.BlockingStateMachine
import ivan.karpiuk.mindful.domain.usecase.CalculateRemainingTimeUseCase
import ivan.karpiuk.mindful.domain.usecase.ConsumeUsageUseCase
import ivan.karpiuk.mindful.domain.usecase.EvaluateBlockingDecisionUseCase
import ivan.karpiuk.mindful.domain.usecase.ResetDailyUsageUseCase
import ivan.karpiuk.mindful.domain.usecase.ValidateLimitUseCase
import kotlinx.datetime.TimeZone
import javax.inject.Singleton
import kotlin.time.Clock

@Module
@InstallIn(SingletonComponent::class)
object DomainModule {
    @Provides
    fun provideClock(): Clock = Clock.System

    // Evaluated lazily at each call site so runtime timezone changes (travel, DST,
    // manual Settings change) are reflected without restarting the process.
    @Provides
    fun provideTimeZone(): () -> TimeZone = { TimeZone.currentSystemDefault() }

    @Provides
    @Singleton
    fun provideEvaluateBlockingDecisionUseCase(
        limitsRepository: LimitsRepository,
        usageRepository: UsageRepository,
        settingsRepository: SettingsRepository,
        clock: Clock,
        timeZone: @JvmSuppressWildcards () -> TimeZone,
    ): EvaluateBlockingDecisionUseCase =
        EvaluateBlockingDecisionUseCase(
            limitsRepository = limitsRepository,
            usageRepository = usageRepository,
            settingsRepository = settingsRepository,
            clock = clock,
            timeZone = timeZone,
        )

    @Provides
    @Singleton
    fun provideConsumeUsageUseCase(
        usageRepository: UsageRepository,
        clock: Clock,
        timeZone: @JvmSuppressWildcards () -> TimeZone,
    ): ConsumeUsageUseCase =
        ConsumeUsageUseCase(
            usageRepository = usageRepository,
            clock = clock,
            timeZone = timeZone,
        )

    @Provides
    @Singleton
    fun provideCalculateRemainingTimeUseCase(
        limitsRepository: LimitsRepository,
        usageRepository: UsageRepository,
        clock: Clock,
        timeZone: @JvmSuppressWildcards () -> TimeZone,
    ): CalculateRemainingTimeUseCase =
        CalculateRemainingTimeUseCase(
            limitsRepository = limitsRepository,
            usageRepository = usageRepository,
            clock = clock,
            timeZone = timeZone,
        )

    @Provides
    @Singleton
    fun provideValidateLimitUseCase(
        limitsRepository: LimitsRepository,
        settingsRepository: SettingsRepository,
    ): ValidateLimitUseCase =
        ValidateLimitUseCase(
            limitsRepository = limitsRepository,
            settingsRepository = settingsRepository,
        )

    @Provides
    @Singleton
    fun provideResetDailyUsageUseCase(usageRepository: UsageRepository): ResetDailyUsageUseCase =
        ResetDailyUsageUseCase(
            usageRepository = usageRepository,
        )

    @Provides
    @Singleton
    fun provideBlockingStateMachine(evaluateBlocking: EvaluateBlockingDecisionUseCase): BlockingStateMachine =
        BlockingStateMachine(
            evaluateBlocking = evaluateBlocking,
        )
}
