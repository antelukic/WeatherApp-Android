package com.lukic.weatherapp.core.data

import com.lukic.weatherapp.core.data.forecast.forecastFrom
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ForecastAggregationTest {

    private val offset = ZoneOffset.ofHours(2)

    /** 12:00 local on 15 June. */
    private val now = Instant.parse("2026-06-15T10:00:00Z")

    @Test
    fun `hourly contains only the steps within the next 24 hours`() {
        val steps = steps(start = now.minus(Duration.ofHours(3)), count = 12)

        val hourly = forecastFrom(steps, offset, now).hourly

        assertEquals(8, hourly.size)
        assertTrue(hourly.all { it.time > now && it.time <= now.plus(Duration.ofHours(24)) })
    }

    @Test
    fun `daily skips today and partly covered days and stops after four days`() {
        // 14:00 local on 15 June, for 5 days: 16–19 June are complete, 15 and 20 June are partial.
        val steps = steps(start = Instant.parse("2026-06-15T12:00:00Z"), count = 40)

        val daily = forecastFrom(steps, offset, now).daily

        assertEquals(
            listOf(
                LocalDate.of(2026, 6, 16),
                LocalDate.of(2026, 6, 17),
                LocalDate.of(2026, 6, 18),
                LocalDate.of(2026, 6, 19),
            ),
            daily.map { it.date },
        )
    }

    @Test
    fun `a day takes its high, low, highest rain chance and midday condition`() {
        // 16 June local, 02:00 to 23:00.
        val start = Instant.parse("2026-06-16T00:00:00Z")
        val steps = steps(start = start, count = 8).mapIndexed { index, step ->
            step.copy(
                temperature = Temperature(
                    kelvin = listOf(285.0, 283.0, 288.0, 294.0, 296.0, 293.0, 290.0, 287.0)[index],
                ),
                precipitationChance = listOf(0, 10, 20, 70, 30, 0, 0, 5)[index],
                condition = if (index == 3) WeatherCondition.Thunderstorm else WeatherCondition.Cloudy,
            )
        }

        val day = forecastFrom(steps, offset, now).daily.single()

        assertEquals(296.0, day.high.kelvin, 0.0)
        assertEquals(283.0, day.low.kelvin, 0.0)
        assertEquals(70, day.precipitationChance)
        // Index 3 is 11:00 local, the step closest to noon.
        assertEquals(WeatherCondition.Thunderstorm, day.condition)
    }

    @Test
    fun `days follow the location time zone`() {
        // 22:00–19:00 UTC is 00:00–21:00 in UTC+2 but spans two dates in UTC.
        val steps = steps(start = Instant.parse("2026-06-15T22:00:00Z"), count = 8)

        val daily = forecastFrom(steps, offset, now).daily

        assertEquals(listOf(LocalDate.of(2026, 6, 16)), daily.map { it.date })
        assertEquals(emptyList<Any>(), forecastFrom(steps, ZoneOffset.UTC, now).daily)
    }

    private fun steps(start: Instant, count: Int) = List(count) { index ->
        HourlyForecast(
            time = start.plus(Duration.ofHours(3L * index)),
            temperature = Temperature(kelvin = 290.0),
            condition = WeatherCondition.Clear,
            isDay = true,
            precipitationChance = 0,
            isHeavyPrecipitation = false,
            windSpeed = Speed(3.0),
            windGust = null,
        )
    }
}
