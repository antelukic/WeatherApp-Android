package com.lukic.weatherapp.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.lukic.weatherapp.core.model.location.City

/** The city's region and country, e.g. "Virginia, United States", or `null` when neither is known. */
@Composable
fun City.regionText(): String? {
    val state = state
    val country = countryCode?.let(::countryDisplayName)
    return when {
        state != null && country != null -> stringResource(R.string.city_region, state, country)
        else -> state ?: country
    }
}
