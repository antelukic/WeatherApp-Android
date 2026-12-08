package com.lukic.weatherapp.core.data

import com.lukic.weatherapp.core.data.mapper.asHourlyForecasts
import com.lukic.weatherapp.core.data.mapper.utcOffset
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import com.lukic.weatherapp.core.network.model.NetworkCondition
import com.lukic.weatherapp.core.network.model.NetworkForecastSys
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkForecastMapperTest {

    @Test
    fun `maps each entry to an hourly forecast`() {
        val forecast = networkForecast(startEpochSeconds = 1_781_524_800, steps = 1)

        val step = forecast.asHourlyForecasts().single()

        assertEquals(Instant.ofEpochSecond(1_781_524_800), step.time)
        assertEquals(290.0, step.temperature.kelvin, 0.0)
        assertEquals(WeatherCondition.Rain, step.condition)
        assertTrue(step.isDay)
        assertEquals(40, step.precipitationChance)
        assertEquals(ZoneOffset.ofHours(2), forecast.utcOffset)
    }

    @Test
    fun `precipitation chance is rounded and kept within 0 to 100`() {
        val entries = networkForecast(steps = 3).entries
        val forecast = networkForecast().copy(
            entries = listOf(
                entries[0].copy(precipitationProbability = 0.456),
                entries[1].copy(precipitationProbability = 1.2),
                entries[2].copy(precipitationProbability = -0.1),
            ),
        )

        assertEquals(listOf(46, 100, 0), forecast.asHourlyForecasts().map { it.precipitationChance })
    }

    @Test
    fun `night comes from the part of day and falls back to the icon`() {
        val entry = networkForecast(steps = 1).entries.single()
        val forecast = networkForecast().copy(
            entries = listOf(
                entry.copy(sys = NetworkForecastSys(partOfDay = "n")),
                entry.copy(sys = null, conditions = listOf(NetworkCondition(id = 800, icon = "01n"))),
                entry.copy(sys = null, conditions = emptyList()),
            ),
        )

        val steps = forecast.asHourlyForecasts()

        assertFalse(steps[0].isDay)
        assertFalse(steps[1].isDay)
        assertTrue(steps[2].isDay)
        assertEquals(WeatherCondition.Unknown, steps[2].condition)
    }
}
