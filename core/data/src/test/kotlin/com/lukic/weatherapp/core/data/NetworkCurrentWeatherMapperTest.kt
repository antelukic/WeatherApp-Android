package com.lukic.weatherapp.core.data

import com.lukic.weatherapp.core.data.mapper.asExternalModel
import com.lukic.weatherapp.core.data.mapper.openWeatherCondition
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class NetworkCurrentWeatherMapperTest {

    private val fetchedAt = Instant.parse("2026-06-15T12:05:00Z")

    @Test
    fun `maps all fields to the domain model`() {
        val weather = networkCurrentWeather(conditionId = 802).asExternalModel(uvIndex = 5.4, fetchedAt = fetchedAt)

        assertEquals("Split", weather.locationName)
        assertEquals("HR", weather.countryCode)
        assertEquals(WeatherCondition.PartlyCloudy, weather.condition)
        assertEquals(294.15, weather.temperature.kelvin, 0.0)
        assertEquals(64, weather.humidity)
        assertEquals(1013.0, weather.pressure.hectopascals, 0.0)
        assertEquals(10_000.0, weather.visibility?.meters)
        assertEquals(5.4, weather.uvIndex?.value)
        assertEquals(ZoneOffset.ofHours(2), weather.utcOffset)
        assertEquals(Instant.ofEpochSecond(1_781_517_600), weather.observedAt)
        assertEquals(fetchedAt, weather.fetchedAt)
    }

    @Test
    fun `missing optional values map to null`() {
        val weather = networkCurrentWeather(country = " ", visibility = null)
            .asExternalModel(uvIndex = null, fetchedAt = fetchedAt)

        assertNull(weather.countryCode)
        assertNull(weather.visibility)
        assertNull(weather.uvIndex)
    }

    @Test
    fun `day and night come from sunrise and sunset`() {
        val day = networkCurrentWeather(observedAt = 1_781_517_600).asExternalModel(null, fetchedAt)
        val night = networkCurrentWeather(observedAt = 1_781_560_000).asExternalModel(null, fetchedAt)

        assertTrue(day.isDay)
        assertFalse(night.isDay)
    }

    @Test
    fun `day and night fall back to the icon suffix without sun times`() {
        val night = networkCurrentWeather(icon = "01n", sunrise = 0, sunset = 0).asExternalModel(null, fetchedAt)

        assertFalse(night.isDay)
    }

    @Test
    fun `condition codes map to categories`() {
        mapOf(
            211 to WeatherCondition.Thunderstorm,
            301 to WeatherCondition.Drizzle,
            500 to WeatherCondition.Rain,
            511 to WeatherCondition.Sleet,
            601 to WeatherCondition.Snow,
            613 to WeatherCondition.Sleet,
            701 to WeatherCondition.Fog,
            741 to WeatherCondition.Fog,
            721 to WeatherCondition.Haze,
            771 to WeatherCondition.Squall,
            781 to WeatherCondition.Tornado,
            800 to WeatherCondition.Clear,
            801 to WeatherCondition.PartlyCloudy,
            804 to WeatherCondition.Cloudy,
            999 to WeatherCondition.Unknown,
        ).forEach { (code, expected) -> assertEquals("code $code", expected, openWeatherCondition(code)) }
    }
}
