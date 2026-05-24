package ivan.karpiuk.mindful.accessibility

import kotlin.time.Duration
import kotlin.time.Instant

internal fun calculateElapsed(
    since: Instant?,
    now: Instant,
): Duration? {
    since ?: return null
    val elapsed = now - since
    return if (elapsed.isPositive()) elapsed else null
}
