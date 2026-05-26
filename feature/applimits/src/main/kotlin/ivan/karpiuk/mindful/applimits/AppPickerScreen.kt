package ivan.karpiuk.mindful.applimits

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.unit.dp
import ivan.karpiuk.mindful.applimits.ui.AppIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPickerScreen(
    uiState: AppPickerUiState,
    modifier: Modifier = Modifier,
    onAppSelected: (packageName: String) -> Unit,
    onBackClick: () -> Unit,
    onSearchQueryChanged: (String) -> Unit,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Add app") },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                ) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.padding(innerPadding),
                ) {
                    item {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchQueryChanged,
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                            placeholder = { Text("Search apps") },
                            singleLine = true,
                        )
                    }

                    if (uiState.apps.isEmpty() && uiState.searchQuery.isNotBlank()) {
                        item {
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                            ) {
                                Text(
                                    text = "No apps matching '${uiState.searchQuery}'",
                                    modifier = Modifier.align(Alignment.Center),
                                )
                            }
                        }
                    } else {
                        items(uiState.apps, key = { it.packageName }) { app ->
                            AppPickerItem(
                                app = app,
                                onAppSelected = onAppSelected,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppPickerItem(
    app: InstalledApp,
    onAppSelected: (packageName: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clickable { onAppSelected(app.packageName) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(packageName = app.packageName, size = 40.dp)
        Text(
            text = app.appName,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        if (app.hasLimit) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Limit set",
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
