package ivan.karpiuk.mindful.applimits

import android.content.Context
import android.content.pm.PackageManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import ivan.karpiuk.mindful.domain.model.AppLimit
import ivan.karpiuk.mindful.domain.model.ValidationResult
import ivan.karpiuk.mindful.domain.repository.LimitsRepository
import ivan.karpiuk.mindful.domain.usecase.ValidateLimitUseCase
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.minutes

private const val MAX_DAILY_MINUTES = 1440

@HiltViewModel(assistedFactory = SetLimitViewModel.Factory::class)
class SetLimitViewModel
    @AssistedInject
    constructor(
        @Assisted val packageName: String,
        private val limitsRepository: LimitsRepository,
        private val validateLimit: ValidateLimitUseCase,
        @ApplicationContext private val context: Context,
    ) : ViewModel() {
        @AssistedFactory
        interface Factory {
            fun create(packageName: String): SetLimitViewModel
        }

        val appName: String =
            context.packageManager.run {
                try {
                    getApplicationLabel(getApplicationInfo(packageName, 0)).toString()
                } catch (_: PackageManager.NameNotFoundException) {
                    packageName
                }
            }

        private val _selectedMinutes = MutableStateFlow(30)
        val selectedMinutes: StateFlow<Int> = _selectedMinutes.asStateFlow()

        private val _validationError = MutableStateFlow<String?>(null)
        val validationError: StateFlow<String?> = _validationError.asStateFlow()

        private val _isSaved = MutableSharedFlow<Unit>()
        val isSaved = _isSaved.asSharedFlow()

        val existingLimit: StateFlow<AppLimit?> =
            flow {
                emit(limitsRepository.getLimit(packageName))
            }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

        init {
            viewModelScope.launch {
                val existing = limitsRepository.getLimit(packageName)
                if (existing != null) {
                    _selectedMinutes.value = existing.dailyLimit.inWholeMinutes.toInt()
                }
            }
        }

        fun onPresetSelected(preset: Int) {
            _selectedMinutes.value = preset
            _validationError.value = null
        }

        fun onCustomMinutesChanged(totalMinutes: Int) {
            _selectedMinutes.value = totalMinutes.coerceIn(1, MAX_DAILY_MINUTES)
            _validationError.value = null
        }

        fun onSave() {
            viewModelScope.launch {
                val duration = _selectedMinutes.value.minutes
                when (val result = validateLimit(packageName, duration)) {
                    is ValidationResult.Invalid -> {
                        _validationError.value = errorMessage(result.reason)
                        return@launch
                    }
                    ValidationResult.Valid -> {
                        limitsRepository.setLimit(AppLimit(packageName, duration))
                        _isSaved.emit(Unit)
                    }
                }
            }
        }

        private fun errorMessage(reason: ValidationResult.Reason): String =
            when (reason) {
                ValidationResult.Reason.NonPositiveDuration -> "Duration must be positive"
                ValidationResult.Reason.ExceedsMaxDuration -> "Duration cannot exceed 24 hours"
                is ValidationResult.Reason.FreeTierLimitReached ->
                    "Free plan supports up to ${reason.maxApps} apps. Upgrade to add more."
            }
    }
