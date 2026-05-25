package ivan.karpiuk.mindful.domain.usecase

import ivan.karpiuk.mindful.domain.model.BlockingCommand
import ivan.karpiuk.mindful.domain.model.BlockingDecision

class BlockingStateMachine(
    private val evaluateBlocking: EvaluateBlockingDecisionUseCase,
) {
    // Writes are serialized by the caller via Dispatchers.Default.limitedParallelism(1),
    // but getCurrentForegroundApp() is a plain non-suspend function callable from any thread,
    // so @Volatile is required for cross-thread visibility.
    @Volatile private var currentForegroundApp: String? = null

    suspend fun onAppForegrounded(packageName: String): BlockingCommand {
        currentForegroundApp = packageName
        return when (val decision = evaluateBlocking(packageName)) {
            is BlockingDecision.Allow -> BlockingCommand.DoNothing
            is BlockingDecision.Block -> BlockingCommand.ShowOverlay(packageName, decision.reason)
        }
    }

    fun onAppBackgrounded(): BlockingCommand {
        currentForegroundApp = null
        return BlockingCommand.DismissOverlay
    }

    fun getCurrentForegroundApp(): String? = currentForegroundApp
}
