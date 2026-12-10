package com.lukic.weatherapp.feature.settings.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesRoute
import kotlinx.serialization.Serializable

/** Navigation 3 key of the saved cities screen. */
@Serializable
data object SavedCitiesNavKey : NavKey

/** The saved cities screen, opened from settings. */
fun EntryProviderScope<NavKey>.savedCitiesEntry(onBack: () -> Unit) {
    entry<SavedCitiesNavKey> { SavedCitiesRoute(onBack = dropUnlessResumed(block = onBack)) }
}
