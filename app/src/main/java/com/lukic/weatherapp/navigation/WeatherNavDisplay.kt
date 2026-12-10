package com.lukic.weatherapp.navigation

import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.lukic.weatherapp.core.ui.transition.LocalSharedTransitionScope
import com.lukic.weatherapp.feature.city.navigation.cityEntry
import com.lukic.weatherapp.feature.city.navigation.toNavKey
import com.lukic.weatherapp.feature.home.navigation.HomeNavKey
import com.lukic.weatherapp.feature.home.navigation.homeEntry
import com.lukic.weatherapp.feature.search.navigation.SearchNavKey
import com.lukic.weatherapp.feature.search.navigation.searchEntry
import com.lukic.weatherapp.feature.settings.navigation.LicensesNavKey
import com.lukic.weatherapp.feature.settings.navigation.SavedCitiesNavKey
import com.lukic.weatherapp.feature.settings.navigation.SettingsNavKey
import com.lukic.weatherapp.feature.settings.navigation.licensesEntry
import com.lukic.weatherapp.feature.settings.navigation.savedCitiesEntry
import com.lukic.weatherapp.feature.settings.navigation.settingsEntry

/**
 * The app's Navigation 3 host. The back stack is owned here and survives process death;
 * each entry gets its own saveable state and ViewModelStore. Screens slide in from the right and back out to the
 * right, and can share elements with the screen they open or return to (see [LocalSharedTransitionScope]).
 */
@Composable
fun WeatherNavDisplay(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(HomeNavKey)
    val slideSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>()
    SharedTransitionLayout(modifier = modifier) {
        CompositionLocalProvider(LocalSharedTransitionScope provides this) {
            NavDisplay(
                backStack = backStack,
                onBack = { backStack.removeLastOrNull() },
                entryDecorators = listOf(
                    rememberSaveableStateHolderNavEntryDecorator(),
                    rememberViewModelStoreNavEntryDecorator(),
                    rememberNavAnimatedVisibilityScopeDecorator(),
                ),
                sharedTransitionScope = this,
                transitionSpec = remember(slideSpec) { slideForward(slideSpec) },
                popTransitionSpec = remember(slideSpec) { slideBack(slideSpec) },
                predictivePopTransitionSpec = remember { predictiveSlideBack() },
                entryProvider = weatherEntryProvider(backStack),
            )
        }
    }
}

/** Every screen of the app and where each one leads. */
private fun weatherEntryProvider(backStack: NavBackStack<NavKey>): (NavKey) -> NavEntry<NavKey> = entryProvider {
    homeEntry(
        onSearchClick = { backStack.add(SearchNavKey) },
        onSettingsClick = { backStack.add(SettingsNavKey) },
    )
    searchEntry(
        onBack = { backStack.removeLastOrNull() },
        onCityClick = { city -> backStack.add(city.toNavKey()) },
    )
    cityEntry(onBack = { backStack.removeLastOrNull() })
    settingsEntry(
        onBack = { backStack.removeLastOrNull() },
        onSavedCitiesClick = { backStack.add(SavedCitiesNavKey) },
        onLicensesClick = { backStack.add(LicensesNavKey) },
    )
    savedCitiesEntry(onBack = { backStack.removeLastOrNull() })
    licensesEntry(onBack = { backStack.removeLastOrNull() })
}
