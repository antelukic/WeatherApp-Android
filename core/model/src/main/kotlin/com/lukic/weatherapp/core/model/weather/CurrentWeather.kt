package com.lukic.weatherapp.core.model.weather

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.units.Distance
import com.lukic.weatherapp.core.model.units.Pressure
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.Temperature
import java.time.Instant
import java.time.ZoneOffset

/** Current conditions for a location. */
data class CurrentWeather(
    val locationName: String,
    /** ISO 3166 country code, or `null` when the provider doesn't report one (e.g. at sea). */
    val countryCode: String?,
    val coordinates: Coordinates,
    val condition: WeatherCondition,
    val isDay: Boolean,
    val temperature: Temperature,
    val feelsLike: Temperature,
    val minTemperature: Temperature,
    val maxTemperature: Temperature,
    /** Relative humidity in percent (0–100). */
    val humidity: Int,
    val pressure: Pressure,
    /** `null` when the provider doesn't report visibility. */
    val visibility: Distance?,
    val windSpeed: Speed,
    /** `null` when the UV source was unavailable; UV is non-essential. */
    val uvIndex: UvIndex?,
    /** When the provider observed these conditions. */
    val observedAt: Instant,
    /** UTC offset of the location, used to render local times. */
    val utcOffset: ZoneOffset,
    /** When this app last fetched the data; drives cache freshness. */
    val fetchedAt: Instant,
)
