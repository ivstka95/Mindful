package ivan.karpiuk.mindful.applimits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ivan.karpiuk.mindful.domain.repository.LimitsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class AppPickerUiState(
    val apps: List<InstalledApp> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
)

@HiltViewModel
class AppPickerViewModel
    @Inject
    constructor(
        private val appsLoader: InstalledAppsLoader,
        private val limitsRepository: LimitsRepository,
    ) : ViewModel() {
        private val _searchQuery = MutableStateFlow("")
        val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

        fun onSearchQueryChanged(query: String) {
            _searchQuery.value = query
        }

        val uiState: StateFlow<AppPickerUiState> =
            combine(
                flow { emit(appsLoader.load()) }.flowOn(Dispatchers.IO),
                limitsRepository.observeAll(),
                _searchQuery,
            ) { apps, limits, query ->
                val limitedPackages = limits.map { it.packageName }.toSet()
                val filtered =
                    apps
                        .map { app -> app.copy(hasLimit = app.packageName in limitedPackages) }
                        .filter { query.isBlank() || it.appName.contains(query, ignoreCase = true) }
                AppPickerUiState(apps = filtered, searchQuery = query, isLoading = false)
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = AppPickerUiState(isLoading = true),
            )
    }
