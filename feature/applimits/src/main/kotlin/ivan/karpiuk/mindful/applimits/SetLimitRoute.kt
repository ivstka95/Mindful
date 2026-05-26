package ivan.karpiuk.mindful.applimits

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SetLimitRoute(
    packageName: String,
    onSaved: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SetLimitViewModel =
        hiltViewModel<SetLimitViewModel, SetLimitViewModel.Factory>(
            creationCallback = { factory -> factory.create(packageName) },
        ),
) {
    val selectedMinutes by viewModel.selectedMinutes.collectAsStateWithLifecycle()
    val validationError by viewModel.validationError.collectAsStateWithLifecycle()
    val existingLimit by viewModel.existingLimit.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.isSaved.collect { onSaved() }
    }

    SetLimitScreen(
        uiState =
            SetLimitUiState(
                appName = viewModel.appName,
                selectedMinutes = selectedMinutes,
                validationError = validationError,
                isEditing = existingLimit != null,
            ),
        modifier = modifier,
        onPresetSelected = viewModel::onPresetSelected,
        onCustomMinutesChanged = viewModel::onCustomMinutesChanged,
        onSave = viewModel::onSave,
        onBackClick = onBackClick,
    )
}
