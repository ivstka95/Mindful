package ivan.karpiuk.mindful

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import ivan.karpiuk.mindful.applimits.AppPickerNavKey
import ivan.karpiuk.mindful.applimits.AppPickerRoute
import ivan.karpiuk.mindful.applimits.LimitsListNavKey
import ivan.karpiuk.mindful.applimits.LimitsListRoute
import ivan.karpiuk.mindful.applimits.SetLimitNavKey
import ivan.karpiuk.mindful.applimits.SetLimitRoute
import ivan.karpiuk.mindful.onboarding.ui.OnboardingRoute

@Composable
fun MainNavigation(
    startDestination: StartDestination,
    modifier: Modifier = Modifier,
) {
    val initialKey: NavKey =
        when (startDestination) {
            StartDestination.Onboarding -> OnboardingNavKey
            StartDestination.Limits -> LimitsListNavKey
        }
    val backStack = rememberNavBackStack(initialKey)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators =
            listOf(
                // SaveableStateHolder MUST come first: ViewModelStoreNavEntryDecorator's init
                // requires LocalSavedStateRegistryOwner which it provides.
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
        entryProvider =
            entryProvider {
                entry<OnboardingNavKey> {
                    OnboardingRoute(
                        onOnboardingComplete = {
                            backStack.clear()
                            backStack.add(LimitsListNavKey)
                        },
                    )
                }

                entry<LimitsListNavKey> {
                    LimitsListRoute(
                        onAddApp = { backStack.add(AppPickerNavKey) },
                        onEditLimit = { packageName -> backStack.add(SetLimitNavKey(packageName)) },
                    )
                }

                entry<AppPickerNavKey> {
                    AppPickerRoute(
                        onAppSelected = { packageName ->
                            backStack.removeLastOrNull()
                            backStack.add(SetLimitNavKey(packageName))
                        },
                        onBackClick = { backStack.removeLastOrNull() },
                    )
                }

                entry<SetLimitNavKey> { key ->
                    SetLimitRoute(
                        packageName = key.packageName,
                        onSaved = {
                            while (backStack.lastOrNull() !is LimitsListNavKey) {
                                backStack.removeLastOrNull() ?: break
                            }
                        },
                        onBackClick = { backStack.removeLastOrNull() },
                    )
                }
            },
    )
}
