package ivan.karpiuk.mindful.applimits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

private const val MINUTES_PER_HOUR = 60
private val PRESET_MINUTES = listOf(15, 30, 45, 60, 90, 120)

data class SetLimitUiState(
    val appName: String,
    val selectedMinutes: Int,
    val validationError: String?,
    val isEditing: Boolean,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetLimitScreen(
    uiState: SetLimitUiState,
    modifier: Modifier = Modifier,
    onPresetSelected: (Int) -> Unit,
    onCustomMinutesChanged: (Int) -> Unit,
    onSave: () -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Set limit for ${uiState.appName}") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            PresetDurationChips(selectedMinutes = uiState.selectedMinutes, onPresetSelected = onPresetSelected)
            CustomDurationInput(selectedMinutes = uiState.selectedMinutes, onCustomMinutesChanged = onCustomMinutesChanged)
            if (uiState.validationError != null) {
                Text(
                    text = uiState.validationError,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = onSave, modifier = Modifier.fillMaxWidth()) {
                Text(if (uiState.isEditing) "Update limit" else "Set limit")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PresetDurationChips(
    selectedMinutes: Int,
    onPresetSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PRESET_MINUTES.forEach { preset ->
            FilterChip(
                selected = selectedMinutes == preset,
                onClick = { onPresetSelected(preset) },
                label = { Text("${preset}m") },
            )
        }
    }
}

@Composable
private fun CustomDurationInput(
    selectedMinutes: Int,
    onCustomMinutesChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        OutlinedTextField(
            value = (selectedMinutes / MINUTES_PER_HOUR).toString(),
            onValueChange = { text ->
                val hours = text.toIntOrNull() ?: 0
                onCustomMinutesChanged(hours * MINUTES_PER_HOUR + selectedMinutes % MINUTES_PER_HOUR)
            },
            modifier = Modifier.width(80.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        Text(" hr ")
        OutlinedTextField(
            value = (selectedMinutes % MINUTES_PER_HOUR).toString(),
            onValueChange = { text ->
                val mins = text.toIntOrNull() ?: 0
                onCustomMinutesChanged(selectedMinutes / MINUTES_PER_HOUR * MINUTES_PER_HOUR + mins)
            },
            modifier = Modifier.width(80.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        Text(" min")
    }
}
