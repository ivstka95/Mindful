package ivan.karpiuk.mindful.accessibility

import android.view.accessibility.AccessibilityEvent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShouldProcessTest {
    @Test
    fun `returns false for wrong event type`() {
        assertFalse(
            shouldProcess(
                eventType = AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
                packageName = "com.instagram.android",
                currentForeground = null,
            ),
        )
    }

    @Test
    fun `returns false for null package name`() {
        assertFalse(
            shouldProcess(
                eventType = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
                packageName = null,
                currentForeground = null,
            ),
        )
    }

    @Test
    fun `returns false when package equals current foreground (deduplication)`() {
        assertFalse(
            shouldProcess(
                eventType = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
                packageName = "com.instagram.android",
                currentForeground = "com.instagram.android",
            ),
        )
    }

    @Test
    fun `returns true for valid new package`() {
        assertTrue(
            shouldProcess(
                eventType = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
                packageName = "com.tiktok.android",
                currentForeground = "com.instagram.android",
            ),
        )
    }
}
