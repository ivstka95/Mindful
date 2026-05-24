package ivan.karpiuk.mindful.blocking

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import dagger.hilt.android.AndroidEntryPoint
import ivan.karpiuk.mindful.domain.model.BlockReason
import ivan.karpiuk.mindful.theme.MindfulTheme
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@AndroidEntryPoint
class BlockOverlayActivity : ComponentActivity() {
    companion object {
        private const val EXTRA_PACKAGE_NAME = "extra_package_name"
        private const val EXTRA_BLOCK_REASON_TYPE = "extra_reason_type"
        private const val EXTRA_LIMIT_MILLIS = "extra_limit_millis"

        private const val REASON_PER_APP = 0
        private const val REASON_TOTAL = 1
        private const val REASON_STRICT = 2

        fun createIntent(
            context: Context,
            packageName: String,
            reason: BlockReason,
        ): Intent =
            Intent(context, BlockOverlayActivity::class.java).apply {
                putExtra(EXTRA_PACKAGE_NAME, packageName)
                when (reason) {
                    is BlockReason.PerAppLimitReached -> {
                        putExtra(EXTRA_BLOCK_REASON_TYPE, REASON_PER_APP)
                        putExtra(EXTRA_LIMIT_MILLIS, reason.limit.inWholeMilliseconds)
                    }
                    BlockReason.TotalLimitReached -> putExtra(EXTRA_BLOCK_REASON_TYPE, REASON_TOTAL)
                    BlockReason.StrictModeActive -> putExtra(EXTRA_BLOCK_REASON_TYPE, REASON_STRICT)
                }
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
    }

    @Inject lateinit var overlayController: OverlayController

    private var blockedAppName by mutableStateOf("")
    private var blockReason: BlockReason by mutableStateOf(BlockReason.StrictModeActive)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Manifest attrs are deprecated on API 27+; runtime calls are required.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
        enableEdgeToEdge()
        updateFromIntent(intent)
        if (isFinishing) return
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                overlayController.dismiss.collect { finish() }
            }
        }
        setContent {
            MindfulTheme {
                BlockOverlayScreen(
                    appName = blockedAppName,
                    reason = blockReason,
                    onClose = {
                        navigateToLauncher()
                        finish()
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        updateFromIntent(intent)
    }

    private fun updateFromIntent(intent: Intent) {
        val packageName =
            intent.getStringExtra(EXTRA_PACKAGE_NAME) ?: run {
                finish()
                return
            }
        blockedAppName = packageManager.getAppName(packageName)
        blockReason = parseBlockReason(intent, packageName)
    }

    private fun navigateToLauncher() {
        try {
            startActivity(
                Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                },
            )
        } catch (e: ActivityNotFoundException) {
            // Kiosk images and stripped OEM builds may have no resolvable home activity.
            // Swallow so the caller can still finish() and dismiss the overlay.
            Timber.e(e, "No home activity to navigate to")
        } catch (e: SecurityException) {
            Timber.e(e, "Not allowed to start home activity")
        }
    }

    private fun PackageManager.getAppName(packageName: String): String =
        try {
            val appInfo = getApplicationInfo(packageName, 0)
            getApplicationLabel(appInfo).toString()
        } catch (_: PackageManager.NameNotFoundException) {
            packageName
        }

    private fun parseBlockReason(
        intent: Intent,
        packageName: String,
    ): BlockReason =
        when (intent.getIntExtra(EXTRA_BLOCK_REASON_TYPE, REASON_STRICT)) {
            REASON_PER_APP ->
                BlockReason.PerAppLimitReached(
                    appPackage = packageName,
                    limit = intent.getLongExtra(EXTRA_LIMIT_MILLIS, 0L).milliseconds,
                )
            REASON_TOTAL -> BlockReason.TotalLimitReached
            else -> BlockReason.StrictModeActive
        }
}
