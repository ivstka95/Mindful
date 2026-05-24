package ivan.karpiuk.mindful.accessibility

import android.view.accessibility.AccessibilityEvent
import kotlin.time.Duration
import kotlin.time.Instant

internal fun shouldProcess(
    eventType: Int,
    packageName: String?,
    currentForeground: String?,
): Boolean {
    if (eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return false
    if (packageName == null) return false
    if (packageName == currentForeground) return false
    return true
}

internal fun calculateElapsed(
    since: Instant?,
    now: Instant,
): Duration? {
    since ?: return null
    val elapsed = now - since
    return if (elapsed.isPositive()) elapsed else null
}
