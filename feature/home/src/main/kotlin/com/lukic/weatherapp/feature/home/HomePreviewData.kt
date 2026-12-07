package com.lukic.weatherapp.feature.home

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.units.Distance
import com.lukic.weatherapp.core.model.units.Pressure
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.UvIndex
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Instant
import java.time.ZoneOffset

/** Deterministic sample data for previews, screenshot tests and UI tests. */
internal object HomePreviewData {
    val weather = CurrentWeather(
        locationName = "Split",
        countryCode = "HR",
        coordinates = Coordinates(latitude = 43.5081, longitude = 16.4402),
        condition = WeatherCondition.PartlyCloudy,
        isDay = true,
        temperature = Temperature(kelvin = 294.15),
        feelsLike = Temperature(kelvin = 293.15),
        minTemperature = Temperature(kelvin = 289.15),
        maxTemperature = Temperature(kelvin = 297.15),
        humidity = 64,
        pressure = Pressure(hectopascals = 1013.0),
        visibility = Distance(meters = 10_000.0),
        windSpeed = Speed(metersPerSecond = 4.0),
        uvIndex = UvIndex(value = 5.4),
        observedAt = Instant.parse("2026-06-15T12:00:00Z"),
        utcOffset = ZoneOffset.ofHours(2),
        fetchedAt = Instant.parse("2026-06-15T12:05:00Z"),
    )

    val success = HomeUiState.Success(
        weather = weather,
        units = UnitPreferences.Metric,
        isRefreshing = false,
        message = null,
    )
}
