package com.lukic.weatherapp.feature.settings.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lukic.weatherapp.feature.settings.SettingsRoute
import kotlinx.serialization.Serializable

/** Navigation 3 key of the settings screen. */
@Serializable
data object SettingsNavKey : NavKey

/** The settings screen, opened from home. */
fun EntryProviderScope<NavKey>.settingsEntry(
    onBack: () -> Unit,
    onSavedCitiesClick: () -> Unit,
    onLicensesClick: () -> Unit,
) {
    entry<SettingsNavKey> {
        SettingsRoute(onBack = onBack, onSavedCitiesClick = onSavedCitiesClick, onLicensesClick = onLicensesClick)
    }
}
