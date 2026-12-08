package com.lukic.weatherapp.core.model.location

/** A place the user can look up the weather for. */
data class City(
    /** Display name, in the user's language where the provider has one. */
    val name: String,
    /** State or region (e.g. "Virginia"), or `null` when the provider has none. */
    val state: String?,
    /** ISO 3166 country code, or `null` when the provider doesn't report one. */
    val countryCode: String?,
    val coordinates: Coordinates,
)
