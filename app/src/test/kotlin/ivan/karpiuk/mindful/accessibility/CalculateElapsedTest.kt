package ivan.karpiuk.mindful.accessibility

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class CalculateElapsedTest {
    @Test
    fun `returns null when since is null`() {
        assertNull(
            calculateElapsed(
                since = null,
                now = Instant.parse("2026-05-09T10:30:00Z"),
            ),
        )
    }

    @Test
    fun `returns null when elapsed is zero`() {
        val now = Instant.parse("2026-05-09T10:30:00Z")
        assertNull(calculateElapsed(since = now, now = now))
    }

    @Test
    fun `returns null when elapsed is negative (clock skew)`() {
        val since = Instant.parse("2026-05-09T10:30:00Z")
        val earlier = Instant.parse("2026-05-09T10:00:00Z")
        assertNull(calculateElapsed(since = since, now = earlier))
    }

    @Test
    fun `returns correct duration for valid elapsed time`() {
        val since = Instant.parse("2026-05-09T10:00:00Z")
        val now = Instant.parse("2026-05-09T10:30:00Z")
        assertEquals(30.minutes, calculateElapsed(since = since, now = now))
    }
}
