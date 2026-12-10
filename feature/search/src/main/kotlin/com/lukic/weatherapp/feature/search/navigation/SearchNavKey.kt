package com.lukic.weatherapp.feature.search.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.ui.dropUnlessResumed
import com.lukic.weatherapp.feature.search.SearchRoute
import kotlinx.serialization.Serializable

/** Navigation 3 key of the city search screen. */
@Serializable
data object SearchNavKey : NavKey

/** The city search screen; [onCityClick] opens the picked city. */
fun EntryProviderScope<NavKey>.searchEntry(onBack: () -> Unit, onCityClick: (City) -> Unit) {
    entry<SearchNavKey> {
        // Ignored while a screen slides, so a double tap opens the city once.
        SearchRoute(
            onBack = dropUnlessResumed(block = onBack),
            onCityClick = dropUnlessResumed(block = onCityClick),
        )
    }
}
