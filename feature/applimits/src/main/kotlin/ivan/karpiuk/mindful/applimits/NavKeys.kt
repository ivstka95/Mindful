package ivan.karpiuk.mindful.applimits

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object LimitsListNavKey : NavKey

@Serializable data object AppPickerNavKey : NavKey

@Serializable data class SetLimitNavKey(
    val packageName: String,
) : NavKey
