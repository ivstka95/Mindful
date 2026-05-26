package ivan.karpiuk.mindful.accessibility

import app.cash.turbine.test
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import ivan.karpiuk.mindful.blocking.OverlayController
import ivan.karpiuk.mindful.domain.model.BlockReason
import ivan.karpiuk.mindful.domain.model.BlockingCommand
import ivan.karpiuk.mindful.domain.usecase.BlockingStateMachine
import ivan.karpiuk.mindful.domain.usecase.ConsumeUsageUseCase
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import kotlin.time.Clock
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant

class ServiceEventProcessorTest {
    private val stateMachine: BlockingStateMachine = mockk()
    private val consumeUsage: ConsumeUsageUseCase = mockk(relaxed = true)
    private val overlayController = OverlayController()

    private var now = Instant.parse("2026-05-09T10:00:00Z")
    private val clock =
        object : Clock {
            override fun now(): Instant = this@ServiceEventProcessorTest.now
        }

    private lateinit var processor: ServiceEventProcessor

    @Before
    fun setUp() {
        every { stateMachine.onAppBackgrounded() } returns BlockingCommand.DismissOverlay
        coEvery { stateMachine.onAppForegrounded(any()) } returns BlockingCommand.DoNothing
        processor = ServiceEventProcessor(stateMachine, consumeUsage, clock, overlayController)
    }

    @Test
    fun `processEvent returns null for duplicate package`() =
        runTest {
            processor.processEvent("com.example.app")
            val result = processor.processEvent("com.example.app")
            assertNull(result)
        }

    @Test
    fun `processEvent returns command for first foreground app`() =
        runTest {
            val result = processor.processEvent("com.example.app")
            assertEquals(BlockingCommand.DoNothing, result)
        }

    @Test
    fun `processEvent returns ShowOverlay for blocked app`() =
        runTest {
            val reason = BlockReason.PerAppLimitReached("com.blocked.app", 30.minutes)
            coEvery { stateMachine.onAppForegrounded("com.blocked.app") } returns
                BlockingCommand.ShowOverlay("com.blocked.app", reason)

            val result = processor.processEvent("com.blocked.app")

            assertEquals(BlockingCommand.ShowOverlay("com.blocked.app", reason), result)
        }

    @Test
    fun `processEvent records elapsed usage for previous app when switching`() =
        runTest {
            processor.processEvent("com.first.app")
            now += 15.minutes
            processor.processEvent("com.second.app")

            coVerify { consumeUsage("com.first.app", 15.minutes) }
        }

    @Test
    fun `processEvent does not record usage for the first foreground app`() =
        runTest {
            processor.processEvent("com.example.app")

            coVerify(exactly = 0) { consumeUsage(any(), any()) }
        }

    @Test
    fun `processEvent calls onAppBackgrounded when switching apps`() =
        runTest {
            processor.processEvent("com.first.app")
            processor.processEvent("com.second.app")

            verify { stateMachine.onAppBackgrounded() }
        }

    @Test
    fun `processEvent emits dismiss signal when switching apps`() =
        runTest {
            overlayController.dismiss.test {
                processor.processEvent("com.first.app")
                processor.processEvent("com.second.app")
                awaitItem()
            }
        }

    @Test
    fun `reset allows same package to be re-processed after reset`() =
        runTest {
            processor.processEvent("com.example.app")
            processor.reset()

            val result = processor.processEvent("com.example.app")

            assertEquals(BlockingCommand.DoNothing, result)
        }
}
