package com.lukic.weatherapp.feature.home.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lukic.weatherapp.feature.home.HomeRoute
import kotlinx.serialization.Serializable

/** Navigation 3 key of the home (current location weather) screen. */
@Serializable
data object HomeNavKey : NavKey

fun EntryProviderScope<NavKey>.homeEntry(onSearchClick: () -> Unit, onSettingsClick: () -> Unit) {
    entry<HomeNavKey> {
        // Ignored while a screen slides, so a double tap opens it once.
        HomeRoute(
            onSearchClick = dropUnlessResumed(block = onSearchClick),
            onSettingsClick = dropUnlessResumed(block = onSettingsClick),
        )
    }
}
