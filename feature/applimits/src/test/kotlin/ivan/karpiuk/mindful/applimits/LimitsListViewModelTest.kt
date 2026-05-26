package ivan.karpiuk.mindful.applimits

import android.content.Context
import app.cash.turbine.test
import io.mockk.every
import io.mockk.mockk
import ivan.karpiuk.mindful.applimits.testing.FakeClock
import ivan.karpiuk.mindful.applimits.testing.FakeLimitsRepository
import ivan.karpiuk.mindful.applimits.testing.FakeUsageRepository
import ivan.karpiuk.mindful.domain.model.DayKey
import ivan.karpiuk.mindful.testing.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class LimitsListViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val limits = FakeLimitsRepository()
    private val usage = FakeUsageRepository()
    private val clock = FakeClock(Instant.parse("2026-05-09T10:00:00Z"))
    private val mockContext = mockk<Context>(relaxed = true)

    private lateinit var vm: LimitsListViewModel

    @Before
    fun setUp() {
        val pm = mockk<android.content.pm.PackageManager>(relaxed = true)
        every { mockContext.packageManager } returns pm
        vm = LimitsListViewModel(mockContext, limits, usage, clock) { TimeZone.UTC }
    }

    @Test
    fun `emits loading initially`() =
        runTest {
            vm.uiState.test {
                assertEquals(true, awaitItem().isLoading)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `emits empty list when no limits configured`() =
        runTest {
            vm.uiState.test {
                skipItems(1) // loading
                val state = awaitItem()
                assertFalse(state.isLoading)
                assertEquals(emptyList<AppLimitDisplay>(), state.limits)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `emits limit display with correct remaining time`() =
        runTest {
            val packageName = "com.example.app"
            val dayKey = DayKey.today(clock, TimeZone.UTC)
            limits.preset(packageName, 30.minutes)
            usage.preset(packageName, dayKey, 10.minutes)

            vm.uiState.test {
                skipItems(1) // loading
                val state = awaitItem()
                val display = state.limits.first()
                assertEquals(20.minutes, display.remaining)
                assertFalse(display.isBlocked)
                assertEquals(10.minutes / 30.minutes, display.usagePercent.toDouble(), 0.01)
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `deleteLimit removes limit from repository`() =
        runTest {
            val packageName = "com.example.app"
            limits.preset(packageName, 30.minutes)

            vm.deleteLimit(packageName)
            advanceUntilIdle()

            assertEquals(null, limits.getLimit(packageName))
        }
}
