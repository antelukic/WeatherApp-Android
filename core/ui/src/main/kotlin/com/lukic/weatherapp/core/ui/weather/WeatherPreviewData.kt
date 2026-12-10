package com.lukic.weatherapp.core.ui.weather

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.units.Distance
import com.lukic.weatherapp.core.model.units.Pressure
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.DailyForecast
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.UvIndex
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** Deterministic sample weather for previews, screenshot tests and UI tests of every feature. */
object WeatherPreviewData {
    val weather = CurrentWeather(
        locationName = "Split",
        countryCode = "HR",
        coordinates = Coordinates(latitude = 43.5081, longitude = 16.4402),
        condition = WeatherCondition.PartlyCloudy,
        isDay = true,
        temperature = Temperature(kelvin = 294.15),
        feelsLike = Temperature(kelvin = 293.15),
        humidity = 64,
        pressure = Pressure(hectopascals = 1013.0),
        visibility = Distance(meters = 10_000.0),
        windSpeed = Speed(metersPerSecond = 4.0),
        uvIndex = UvIndex(value = 5.4),
        observedAt = Instant.parse("2026-06-15T12:00:00Z"),
        utcOffset = ZoneOffset.ofHours(2),
        fetchedAt = Instant.parse("2026-06-15T12:05:00Z"),
    )

    /** Celsius values for the forecast below, so it reads naturally in previews. */
    private fun celsius(value: Double) = Temperature(kelvin = value + 273.15)

    val forecast = Forecast(
        hourly = listOf(
            Triple(23.0, WeatherCondition.PartlyCloudy, 0),
            Triple(22.0, WeatherCondition.Cloudy, 10),
            Triple(19.0, WeatherCondition.Rain, 60),
            // 100% is the widest rain chance the hourly strip has to fit.
            Triple(17.0, WeatherCondition.Rain, 100),
            Triple(16.0, WeatherCondition.Cloudy, 0),
            Triple(16.0, WeatherCondition.Clear, 0),
            Triple(19.0, WeatherCondition.Clear, 0),
            Triple(23.0, WeatherCondition.PartlyCloudy, 0),
        ).mapIndexed { index, (temperature, condition, precipitationChance) ->
            // 15:00 local time onwards, in 3-hour steps.
            val time = Instant.parse("2026-06-15T13:00:00Z").plus(Duration.ofHours(STEP_HOURS * index))
            val localHour = time.atOffset(ZoneOffset.ofHours(2)).hour
            HourlyForecast(
                time = time,
                temperature = celsius(temperature),
                condition = condition,
                isDay = localHour in DAYLIGHT_START_HOUR..DAYLIGHT_END_HOUR,
                precipitationChance = precipitationChance,
                isHeavyPrecipitation = false,
                windSpeed = Speed(3.0),
                windGust = null,
            )
        },
        daily = listOf(
            DailyForecast(LocalDate.of(2026, 6, 16), celsius(25.0), celsius(16.0), WeatherCondition.Clear, 0),
            DailyForecast(LocalDate.of(2026, 6, 17), celsius(22.0), celsius(15.0), WeatherCondition.Rain, 70),
            DailyForecast(LocalDate.of(2026, 6, 18), celsius(21.0), celsius(14.0), WeatherCondition.Thunderstorm, 90),
            DailyForecast(LocalDate.of(2026, 6, 19), celsius(24.0), celsius(15.0), WeatherCondition.PartlyCloudy, 10),
        ),
        utcOffset = ZoneOffset.ofHours(2),
    )

    private const val STEP_HOURS = 3L
    private const val DAYLIGHT_START_HOUR = 6
    private const val DAYLIGHT_END_HOUR = 20
}
