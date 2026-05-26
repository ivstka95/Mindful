package ivan.karpiuk.mindful.accessibility

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PackageFilterTest {
    private val filter = PackageFilter(ownPackageName = "ivan.karpiuk.mindful")

    @Test
    fun `ignores own package`() {
        assertTrue(filter.shouldIgnore("ivan.karpiuk.mindful"))
    }

    @Test
    fun `ignores own debug package via separate filter instance`() {
        val debugFilter = PackageFilter("ivan.karpiuk.mindful.debug")
        assertTrue(debugFilter.shouldIgnore("ivan.karpiuk.mindful.debug"))
    }

    @Test
    fun `ignores systemui`() {
        assertTrue(filter.shouldIgnore("com.android.systemui"))
    }

    @Test
    fun `ignores android package`() {
        assertTrue(filter.shouldIgnore("android"))
    }

    @Test
    fun `ignores pixel launcher`() {
        assertTrue(filter.shouldIgnore("com.google.android.apps.nexuslauncher"))
    }

    @Test
    fun `does not ignore regular apps`() {
        assertFalse(filter.shouldIgnore("com.instagram.android"))
        assertFalse(filter.shouldIgnore("com.tiktok.android"))
        assertFalse(filter.shouldIgnore("com.google.android.youtube"))
    }

    @Test
    fun `does not ignore unlisted apps with launcher in the name`() {
        // Substring matching on "launcher" was removed because it silently bypassed
        // user-configured blocks for any *launcher* package (e.g. com.somegame.gamelauncher).
        // Unlisted OEM launchers will be processed by BlockingStateMachine; since users
        // never set limits on their home screen, the cost is one extra repository read.
        assertFalse(filter.shouldIgnore("com.example.some.OemLauncherApp"))
        assertFalse(filter.shouldIgnore("com.example.MyLauncherWidget"))
        assertFalse(filter.shouldIgnore("com.somegame.gamelauncher"))
    }

    @Test
    fun `isLauncher returns true for known OEM launchers`() {
        assertTrue(filter.isLauncher("com.android.launcher3"))
        assertTrue(filter.isLauncher("com.google.android.apps.nexuslauncher"))
        assertTrue(filter.isLauncher("com.miui.home"))
        assertTrue(filter.isLauncher("com.sec.android.app.launcher"))
    }

    @Test
    fun `isLauncher returns false for systemui and android framework`() {
        assertFalse(filter.isLauncher("com.android.systemui"))
        assertFalse(filter.isLauncher("android"))
    }

    @Test
    fun `isLauncher returns false for regular apps and own package`() {
        assertFalse(filter.isLauncher("com.instagram.android"))
        assertFalse(filter.isLauncher("ivan.karpiuk.mindful"))
    }
}
