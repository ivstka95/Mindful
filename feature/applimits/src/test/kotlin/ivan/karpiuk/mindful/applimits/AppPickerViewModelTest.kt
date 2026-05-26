package ivan.karpiuk.mindful.applimits

import app.cash.turbine.test
import ivan.karpiuk.mindful.applimits.testing.FakeAppsLoader
import ivan.karpiuk.mindful.applimits.testing.FakeLimitsRepository
import ivan.karpiuk.mindful.testing.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.minutes

class AppPickerViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val limits = FakeLimitsRepository()

    private fun makeVm(apps: List<InstalledApp> = emptyList()): AppPickerViewModel = AppPickerViewModel(FakeAppsLoader(apps), limits)

    @Test
    fun `emits loading initially`() =
        runTest {
            val vm = makeVm()
            vm.uiState.test {
                assertTrue(awaitItem().isLoading)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `marks apps with existing limits as hasLimit true`() =
        runTest {
            val packageName = "com.test.app"
            limits.preset(packageName, 30.minutes)
            val vm = makeVm(listOf(InstalledApp(packageName, "Test App")))

            vm.uiState.test {
                skipItems(1) // loading
                val state = awaitItem()
                assertTrue(state.apps.first { it.packageName == packageName }.hasLimit)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `filters by search query`() =
        runTest {
            val vm =
                makeVm(
                    listOf(
                        InstalledApp("com.instagram.android", "Instagram"),
                        InstalledApp("com.zhiliaoapp.musically", "TikTok"),
                        InstalledApp("com.google.android.youtube", "YouTube"),
                    ),
                )

            vm.uiState.test {
                skipItems(1) // loading
                awaitItem() // full list
                vm.onSearchQueryChanged("tik")
                val filtered = awaitItem()
                assertEquals(1, filtered.apps.size)
                assertEquals("TikTok", filtered.apps.first().appName)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `search is case-insensitive`() =
        runTest {
            val vm = makeVm(listOf(InstalledApp("com.instagram.android", "Instagram")))

            vm.uiState.test {
                skipItems(1) // loading
                awaitItem() // full list
                vm.onSearchQueryChanged("INSTAGRAM")
                val filtered = awaitItem()
                assertEquals(1, filtered.apps.size)
                cancelAndIgnoreRemainingEvents()
            }
        }
}
