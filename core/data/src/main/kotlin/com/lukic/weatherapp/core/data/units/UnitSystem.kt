package com.lukic.weatherapp.core.data.units

import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.units.UnitPreferences

/**
 * Derives display units from the device locale.
 *
 * @param countryCode ISO 3166 region of the locale, e.g. "US".
 * @param prefersFahrenheit the user's temperature preference as resolved by
 * `androidx.core.text.util.LocalePreferences` (honours Android 14 regional preferences).
 */
internal fun unitPreferencesFor(countryCode: String, prefersFahrenheit: Boolean): UnitPreferences {
    val country = countryCode.uppercase()
    val usesMiles = country in MILES_COUNTRIES
    val usesInchesOfMercury = country in INCHES_OF_MERCURY_COUNTRIES
    return UnitPreferences(
        temperature = if (prefersFahrenheit) TemperatureUnit.Fahrenheit else TemperatureUnit.Celsius,
        speed = if (usesMiles) SpeedUnit.MilesPerHour else SpeedUnit.KilometersPerHour,
        distance = if (usesMiles) DistanceUnit.Miles else DistanceUnit.Kilometers,
        pressure = if (usesInchesOfMercury) PressureUnit.InchesOfMercury else PressureUnit.Hectopascals,
    )
}

/** Countries that measure road speed and distance in miles. */
private val MILES_COUNTRIES = setOf("US", "GB", "LR", "MM")

/** Countries that report barometric pressure in inches of mercury. */
private val INCHES_OF_MERCURY_COUNTRIES = setOf("US")
