package com.lukic.weatherapp.feature.settings.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lukic.weatherapp.feature.settings.licenses.LicensesRoute
import kotlinx.serialization.Serializable

/** Navigation 3 key of the open-source licenses screen. */
@Serializable
data object LicensesNavKey : NavKey

/** The open-source licenses screen, opened from settings. */
fun EntryProviderScope<NavKey>.licensesEntry(onBack: () -> Unit) {
    entry<LicensesNavKey> { LicensesRoute(onBack = dropUnlessResumed(block = onBack)) }
}
