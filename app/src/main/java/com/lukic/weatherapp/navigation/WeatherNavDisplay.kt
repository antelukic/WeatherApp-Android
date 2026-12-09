package com.lukic.weatherapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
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
 * each entry gets its own saveable state and ViewModelStore.
 */
@Composable
fun WeatherNavDisplay(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(HomeNavKey)
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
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
        },
    )
}
