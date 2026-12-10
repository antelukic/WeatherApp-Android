// Fixture values: what each number means is in its parameter's name.
@file:Suppress("MagicNumber")

package com.lukic.weatherapp.feature.widget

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

/** Weather for the widget's device tests: Zagreb (UTC+1), with everything a test doesn't care about filled in. */
internal object WidgetTestData {
    fun celsius(value: Double) = Temperature(value + 273.15)

    fun currentWeather(temperature: Double, condition: WeatherCondition) = CurrentWeather(
        locationName = "Zagreb",
        countryCode = "HR",
        coordinates = Coordinates(45.81, 15.98),
        condition = condition,
        isDay = true,
        temperature = celsius(temperature),
        feelsLike = celsius(temperature),
        humidity = 80,
        pressure = Pressure(1015.0),
        visibility = Distance(10_000.0),
        windSpeed = Speed(3.0),
        uvIndex = null,
        observedAt = Instant.parse("2026-12-09T13:00:00Z"),
        utcOffset = ZoneOffset.ofHours(1),
        fetchedAt = Instant.parse("2026-12-09T13:00:00Z"),
    )

    fun hour(time: Instant, temperature: Double) = HourlyForecast(
        time = time,
        temperature = celsius(temperature),
        condition = WeatherCondition.Cloudy,
        isDay = true,
        precipitationChance = 0,
        isHeavyPrecipitation = false,
        windSpeed = Speed(3.0),
        windGust = null,
    )
}
