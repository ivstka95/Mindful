package ivan.karpiuk.mindful.blocking

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ivan.karpiuk.mindful.domain.model.BlockReason
import kotlin.time.Duration.Companion.minutes

@Composable
fun BlockOverlayScreen(
    appName: String,
    reason: BlockReason,
    modifier: Modifier = Modifier,
    onClose: () -> Unit,
) {
    BackHandler(enabled = true, onBack = onClose)

    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Time's up",
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text =
                    when (reason) {
                        is BlockReason.PerAppLimitReached ->
                            "You've used $appName for ${reason.limit.inWholeMinutes} min today"
                        BlockReason.TotalLimitReached ->
                            "You've reached your total daily screen time limit"
                        BlockReason.StrictModeActive ->
                            "$appName is blocked in strict mode"
                    },
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(56.dp))

            Button(
                onClick = onClose,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Close $appName")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun BlockOverlayScreenPreview() {
    BlockOverlayScreen(
        appName = "Instagram",
        reason =
            BlockReason.PerAppLimitReached(
                appPackage = "com.instagram.android",
                limit = 30.minutes,
            ),
        onClose = {},
    )
}
