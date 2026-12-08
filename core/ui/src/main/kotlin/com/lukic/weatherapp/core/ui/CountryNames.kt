package com.lukic.weatherapp.core.ui

import java.util.IllformedLocaleException
import java.util.Locale

/** The country's name in the user's language ("HR" → "Croatia"); the raw code when it isn't a valid region. */
fun countryDisplayName(countryCode: String): String = try {
    Locale.Builder().setRegion(countryCode).build().displayCountry.ifBlank { countryCode }
} catch (
    @Suppress("SwallowedException") e: IllformedLocaleException,
) {
    countryCode
}
