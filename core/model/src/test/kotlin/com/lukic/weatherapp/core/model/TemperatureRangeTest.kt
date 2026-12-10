package com.lukic.weatherapp.core.model

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.units.Distance
import com.lukic.weatherapp.core.model.units.Pressure
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import com.lukic.weatherapp.core.model.weather.stepsLeftToday
import com.lukic.weatherapp.core.model.weather.todayTemperatureRange
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

class TemperatureRangeTest {

    private val offset = ZoneOffset.ofHours(1)

    // 14:00 local time.
    private val now = Instant.parse("2026-12-09T13:00:00Z")

    @Test
    fun `steps left today are after now and before local midnight`() {
        val forecast = forecast(
            step("2026-12-09T12:00:00Z", 9.0), // Before now.
            step("2026-12-09T15:00:00Z", 8.0),
            step("2026-12-09T21:00:00Z", 3.0), // 22:00 local.
            step("2026-12-09T23:00:00Z", 1.0), // Midnight local: tomorrow.
        )

        assertEquals(listOf(8.0, 3.0), forecast.stepsLeftToday(now).map { it.temperature.celsius() })
    }

    @Test
    fun `today's range includes the temperature now`() {
        val forecast = forecast(step("2026-12-09T15:00:00Z", 8.0), step("2026-12-09T21:00:00Z", 3.0))

        val range = todayTemperatureRange(current(temperature = 10.0), forecast, now)

        assertEquals(3.0, range.low.celsius(), DELTA)
        assertEquals(10.0, range.high.celsius(), DELTA)
    }

    @Test
    fun `late in the day the range is the temperature now`() {
        val range = todayTemperatureRange(current(temperature = 5.0), forecast(), now)

        assertEquals(5.0, range.low.celsius(), DELTA)
        assertEquals(5.0, range.high.celsius(), DELTA)
    }

    private fun Temperature.celsius() = kelvin - KELVIN_OFFSET

    private fun forecast(vararg steps: HourlyForecast) =
        Forecast(hourly = steps.toList(), daily = emptyList(), utcOffset = offset)

    private fun step(time: String, celsius: Double) = HourlyForecast(
        time = Instant.parse(time),
        temperature = Temperature(celsius + KELVIN_OFFSET),
        condition = WeatherCondition.Cloudy,
        isDay = true,
        precipitationChance = 0,
        isHeavyPrecipitation = false,
        windSpeed = Speed(3.0),
        windGust = null,
    )

    private fun current(temperature: Double) = CurrentWeather(
        locationName = "Zagreb",
        countryCode = "HR",
        coordinates = Coordinates(45.81, 15.98),
        condition = WeatherCondition.Cloudy,
        isDay = true,
        temperature = Temperature(temperature + KELVIN_OFFSET),
        feelsLike = Temperature(temperature + KELVIN_OFFSET),
        humidity = 80,
        pressure = Pressure(1015.0),
        visibility = Distance(10_000.0),
        windSpeed = Speed(3.0),
        uvIndex = null,
        observedAt = now,
        utcOffset = offset,
        fetchedAt = now,
    )

    private companion object {
        const val KELVIN_OFFSET = 273.15
        const val DELTA = 1e-9
    }
}
