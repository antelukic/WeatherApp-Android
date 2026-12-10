// Fixture values: what each number means is in its parameter's name.
@file:Suppress("MagicNumber")

package com.lukic.weatherapp.core.testing

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.units.Distance
import com.lukic.weatherapp.core.model.units.Pressure
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Instant
import java.time.ZoneOffset

/** Weather for tests: Zagreb (UTC+1) in winter, with everything a test doesn't care about filled in. */
object WeatherTestData {
    fun celsius(value: Double) = Temperature(value + 273.15)

    fun currentWeather(
        temperature: Double = 4.0,
        condition: WeatherCondition = WeatherCondition.PartlyCloudy,
        isDay: Boolean = true,
        fetchedAt: Instant = Instant.parse("2026-12-09T06:00:00Z"),
        locationName: String = "Zagreb",
        countryCode: String? = "HR",
    ) = CurrentWeather(
        locationName = locationName,
        countryCode = countryCode,
        coordinates = Coordinates(45.81, 15.98),
        condition = condition,
        isDay = isDay,
        temperature = celsius(temperature),
        feelsLike = celsius(temperature - 2),
        humidity = 80,
        pressure = Pressure(1015.0),
        visibility = Distance(10_000.0),
        windSpeed = Speed(3.0),
        uvIndex = null,
        observedAt = fetchedAt,
        utcOffset = ZoneOffset.ofHours(1),
        fetchedAt = fetchedAt,
    )

    fun hour(
        time: Instant,
        temperature: Double,
        condition: WeatherCondition = WeatherCondition.Cloudy,
        isDay: Boolean = true,
    ) = HourlyForecast(
        time = time,
        temperature = celsius(temperature),
        condition = condition,
        isDay = isDay,
        precipitationChance = 0,
        isHeavyPrecipitation = false,
        windSpeed = Speed(3.0),
        windGust = null,
    )
}
