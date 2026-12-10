package com.lukic.weatherapp.feature.settings.navigation

import androidx.lifecycle.compose.dropUnlessResumed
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
        // Ignored while a screen slides, so a double tap opens or closes it once.
        SettingsRoute(
            onBack = dropUnlessResumed(block = onBack),
            onSavedCitiesClick = dropUnlessResumed(block = onSavedCitiesClick),
            onLicensesClick = dropUnlessResumed(block = onLicensesClick),
        )
    }
}
