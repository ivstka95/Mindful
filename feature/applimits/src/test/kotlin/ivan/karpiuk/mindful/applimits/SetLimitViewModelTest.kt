package ivan.karpiuk.mindful.applimits

import android.content.Context
import app.cash.turbine.test
import io.mockk.mockk
import ivan.karpiuk.mindful.applimits.testing.FakeLimitsRepository
import ivan.karpiuk.mindful.applimits.testing.FakeSettingsRepository
import ivan.karpiuk.mindful.domain.model.AppLimit
import ivan.karpiuk.mindful.domain.usecase.ValidateLimitUseCase
import ivan.karpiuk.mindful.testing.MainDispatcherRule
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.minutes

class SetLimitViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val limits = FakeLimitsRepository()
    private val settings = FakeSettingsRepository()
    private val mockContext = mockk<Context>(relaxed = true)

    private fun makeVm(packageName: String = "com.example.test"): SetLimitViewModel =
        SetLimitViewModel(
            packageName = packageName,
            limitsRepository = limits,
            validateLimit = ValidateLimitUseCase(limits, settings),
            context = mockContext,
        )

    @Test
    fun `initializes with 30 minutes by default when no existing limit`() =
        runTest {
            val vm = makeVm()
            advanceUntilIdle()
            assertEquals(30, vm.selectedMinutes.value)
        }

    @Test
    fun `initializes with existing limit when editing`() =
        runTest {
            limits.preset("com.example.test", 60.minutes)
            val vm = makeVm()
            advanceUntilIdle()
            assertEquals(60, vm.selectedMinutes.value)
        }

    @Test
    fun `onSave emits isSaved and persists limit when valid`() =
        runTest {
            val vm = makeVm()
            vm.onPresetSelected(30)

            vm.isSaved.test {
                vm.onSave()
                awaitItem()
                cancelAndIgnoreRemainingEvents()
            }

            assertEquals(AppLimit("com.example.test", 30.minutes), limits.getLimit("com.example.test"))
        }

    @Test
    fun `onSave shows validationError when free tier limit reached`() =
        runTest {
            settings.freeTierMaxApps = 0
            val vm = makeVm(packageName = "com.new.app")

            vm.onPresetSelected(30)
            vm.onSave()
            advanceUntilIdle()

            assertNotNull(vm.validationError.value)
        }
}
