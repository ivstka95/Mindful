package ivan.karpiuk.mindful.applimits

import kotlin.time.Duration

data class AppLimitDisplay(
    val packageName: String,
    val appName: String,
    val dailyLimit: Duration,
    val usedToday: Duration,
    val remaining: Duration,
) {
    val isBlocked: Boolean get() = remaining <= Duration.ZERO
    val usagePercent: Float get() = (usedToday / dailyLimit).toFloat().coerceIn(0f, 1f)
}
