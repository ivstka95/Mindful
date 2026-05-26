package ivan.karpiuk.mindful

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ivan.karpiuk.mindful.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

sealed interface StartDestination {
    data object Onboarding : StartDestination

    data object Limits : StartDestination
}

@HiltViewModel
class MainViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
    ) : ViewModel() {
        val startDestination: StateFlow<StartDestination?> =
            flow {
                val completed = settingsRepository.hasCompletedOnboarding()
                emit(if (completed) StartDestination.Limits else StartDestination.Onboarding)
            }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    }
