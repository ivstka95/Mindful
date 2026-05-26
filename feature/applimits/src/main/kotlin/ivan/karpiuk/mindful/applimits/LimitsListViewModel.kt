package ivan.karpiuk.mindful.applimits

import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ivan.karpiuk.mindful.domain.model.DayKey
import ivan.karpiuk.mindful.domain.repository.LimitsRepository
import ivan.karpiuk.mindful.domain.repository.UsageRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import javax.inject.Inject
import kotlin.time.Clock
import kotlin.time.Duration

data class LimitsListUiState(
    val limits: List<AppLimitDisplay> = emptyList(),
    val isLoading: Boolean = true,
)

@HiltViewModel
class LimitsListViewModel
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val limitsRepository: LimitsRepository,
        private val usageRepository: UsageRepository,
        private val clock: Clock,
        private val timeZone: @JvmSuppressWildcards () -> TimeZone,
    ) : ViewModel() {
        val uiState: StateFlow<LimitsListUiState> =
            limitsRepository
                .observeAll()
                .map { limits ->
                    val dayKey = DayKey.today(clock, timeZone())
                    val displays =
                        limits
                            .map { limit ->
                                val usedToday = usageRepository.getTodayUsage(limit.packageName, dayKey)
                                val remaining = maxOf(limit.dailyLimit - usedToday, Duration.ZERO)
                                AppLimitDisplay(
                                    packageName = limit.packageName,
                                    appName = context.packageManager.getAppName(limit.packageName),
                                    dailyLimit = limit.dailyLimit,
                                    usedToday = usedToday,
                                    remaining = remaining,
                                )
                            }.sortedBy { it.appName }
                    LimitsListUiState(limits = displays, isLoading = false)
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000),
                    initialValue = LimitsListUiState(isLoading = true),
                )

        fun deleteLimit(packageName: String) {
            viewModelScope.launch { limitsRepository.removeLimit(packageName) }
        }

        private fun PackageManager.getAppName(packageName: String): String =
            try {
                val appInfo = getApplicationInfo(packageName, 0)
                getApplicationLabel(appInfo).toString()
            } catch (_: PackageManager.NameNotFoundException) {
                packageName
            }
    }
