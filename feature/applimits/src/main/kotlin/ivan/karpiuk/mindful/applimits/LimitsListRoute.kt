package ivan.karpiuk.mindful.applimits

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LimitsListRoute(
    onAddApp: () -> Unit,
    onEditLimit: (packageName: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LimitsListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LimitsListScreen(
        uiState = uiState,
        modifier = modifier,
        onAddApp = onAddApp,
        onEditLimit = onEditLimit,
        onDeleteLimit = viewModel::deleteLimit,
    )
}
