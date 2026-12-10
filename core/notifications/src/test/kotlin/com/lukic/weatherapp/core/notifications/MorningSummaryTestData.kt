package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.units.Distance
import com.lukic.weatherapp.core.model.units.Pressure
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Instant
import java.time.ZoneOffset

internal object MorningSummaryTestData {
    fun celsius(value: Double) = Temperature(value + 273.15)

    /** Zagreb at 07:00 local time (UTC+1), 4 °C and partly cloudy. */
    val current = CurrentWeather(
        locationName = "Zagreb",
        countryCode = "HR",
        coordinates = Coordinates(45.81, 15.98),
        condition = WeatherCondition.PartlyCloudy,
        isDay = true,
        temperature = celsius(4.0),
        feelsLike = celsius(2.0),
        humidity = 80,
        pressure = Pressure(1015.0),
        visibility = Distance(10_000.0),
        windSpeed = Speed(3.0),
        uvIndex = null,
        observedAt = Instant.parse("2026-12-09T06:00:00Z"),
        utcOffset = ZoneOffset.ofHours(1),
        fetchedAt = Instant.parse("2026-12-09T06:00:00Z"),
    )
}
