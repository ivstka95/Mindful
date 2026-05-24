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
    fun `ignores unknown launcher by name pattern`() {
        assertTrue(filter.shouldIgnore("com.example.some.OemLauncherApp"))
    }

    @Test
    fun `does not ignore regular apps`() {
        assertFalse(filter.shouldIgnore("com.instagram.android"))
        assertFalse(filter.shouldIgnore("com.tiktok.android"))
        assertFalse(filter.shouldIgnore("com.google.android.youtube"))
    }

    @Test
    fun `ignores apps containing launcher in name (acceptable false positive)`() {
        assertTrue(filter.shouldIgnore("com.example.MyLauncherWidget"))
    }
}
