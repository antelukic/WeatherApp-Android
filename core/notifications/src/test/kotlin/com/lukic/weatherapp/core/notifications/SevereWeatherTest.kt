package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import com.lukic.weatherapp.core.model.notification.SevereWeatherType
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SevereWeatherTest {

    private val now = Instant.parse("2026-12-10T11:00:00Z")
    private val zagreb = Coordinates(45.81, 15.98)
    private val split = Coordinates(43.51, 16.44)

    private fun hours(hours: Int): Instant = now.plusSeconds(hours * 3_600L)

    private fun kmh(value: Double) = Speed(value / 3.6)

    private fun step(
        hours: Int,
        condition: WeatherCondition = WeatherCondition.Cloudy,
        chance: Int = 0,
        heavy: Boolean = false,
        wind: Speed = kmh(20.0),
        gust: Speed? = null,
    ) = HourlyForecast(
        time = hours(hours),
        temperature = MorningSummaryTestData.celsius(5.0),
        condition = condition,
        isDay = true,
        precipitationChance = chance,
        isHeavyPrecipitation = heavy,
        windSpeed = wind,
        windGust = gust,
    )

    private fun storm(hours: Int, chance: Int = 70) = step(hours, WeatherCondition.Thunderstorm, chance)

    private fun gale(hours: Int, gust: Double = 85.0) = step(hours, gust = kmh(gust))

    private fun forecast(vararg steps: HourlyForecast) =
        Forecast(hourly = steps.toList(), daily = emptyList(), utcOffset = ZoneOffset.ofHours(1))

    private fun check(
        forecast: Forecast,
        announced: AnnouncedSevereWeather? = null,
        at: Instant = now,
        coordinates: Coordinates = zagreb,
    ) = checkSevereWeather(
        place = "Zagreb",
        coordinates = coordinates,
        forecast = forecast,
        now = at,
        announced = announced,
    )

    @Test
    fun `each type is recognized from its step`() {
        assertTrue(storm(3, chance = 50).has(SevereWeatherType.Thunderstorm))
        assertFalse(storm(3, chance = 49).has(SevereWeatherType.Thunderstorm))

        assertTrue(step(3, WeatherCondition.Rain, 60, heavy = true).has(SevereWeatherType.HeavyRain))
        assertFalse(step(3, WeatherCondition.Rain, 90, heavy = false).has(SevereWeatherType.HeavyRain))
        assertFalse(step(3, WeatherCondition.Rain, 40, heavy = true).has(SevereWeatherType.HeavyRain))

        assertTrue(step(3, WeatherCondition.Snow, 60, heavy = true).has(SevereWeatherType.HeavySnow))
        assertFalse(step(3, WeatherCondition.Snow, 60, heavy = true).has(SevereWeatherType.HeavyRain))

        assertTrue(gale(3, gust = 75.0).has(SevereWeatherType.StrongWind))
        assertFalse(gale(3, gust = 74.0).has(SevereWeatherType.StrongWind))
        // Without gusts the average wind counts.
        assertTrue(step(3, wind = kmh(80.0)).has(SevereWeatherType.StrongWind))
    }

    @Test
    fun `one event is announced with its start, chance and the end of its run`() {
        val result = check(forecast(step(3), storm(6, chance = 70), storm(9, chance = 90), step(12)))

        val event = result.alert?.events?.single()
        assertEquals(SevereWeatherType.Thunderstorm, event?.type)
        assertEquals(hours(6), event?.startsAt)
        // The last step, at 9, covers the 3 hours up to 12.
        assertEquals(hours(12), event?.endsAt)
        assertEquals(70, event?.chance)
        assertEquals(
            AnnouncedSevereWeather(mapOf(SevereWeatherType.Thunderstorm to hours(9)), zagreb),
            result.announced,
        )
    }

    @Test
    fun `strong wind reports its strongest gusts`() {
        val event = check(forecast(gale(3, gust = 80.0), gale(6, gust = 95.0))).alert?.events?.single()

        assertEquals(95.0, event?.gust?.kilometersPerHour ?: 0.0, 0.001)
    }

    @Test
    fun `several new types arrive in one alert, earliest first`() {
        val result = check(forecast(step(3), gale(6), storm(9)))

        assertEquals("Zagreb", result.alert?.place)
        assertEquals(
            listOf(SevereWeatherType.StrongWind, SevereWeatherType.Thunderstorm),
            result.alert?.events?.map { it.type },
        )
        // The alert is over when its last event is.
        assertEquals(hours(12), result.alert?.endsAt)
    }

    @Test
    fun `only the next 12 hours count`() {
        assertEquals(SevereWeatherCheck(), check(forecast(step(3), storm(15))))
        assertEquals(SevereWeatherCheck(), check(forecast(storm(-3), step(3))))
        assertEquals(hours(12), check(forecast(storm(12))).alert?.events?.single()?.startsAt)
    }

    @Test
    fun `an announced event isn't announced again, and its end follows the forecast`() {
        val announced = AnnouncedSevereWeather(mapOf(SevereWeatherType.Thunderstorm to hours(6)), zagreb)

        val result = check(forecast(storm(3), storm(6), storm(9)), announced)

        assertNull(result.alert)
        assertEquals(
            AnnouncedSevereWeather(mapOf(SevereWeatherType.Thunderstorm to hours(9)), zagreb),
            result.announced,
        )
    }

    @Test
    fun `a new type is announced on its own, without repeating the announced one`() {
        val announced = AnnouncedSevereWeather(mapOf(SevereWeatherType.Thunderstorm to hours(6)), zagreb)

        val result = check(forecast(storm(3), gale(6)), announced)

        assertEquals(listOf(SevereWeatherType.StrongWind), result.alert?.events?.map { it.type })
        assertEquals(
            AnnouncedSevereWeather(
                // The storm keeps its announced end, even though the forecast now ends it earlier.
                mapOf(SevereWeatherType.Thunderstorm to hours(6), SevereWeatherType.StrongWind to hours(6)),
                zagreb,
            ),
            result.announced,
        )
    }

    @Test
    fun `a step without the type ends its event, so a later run is new`() {
        val announced = AnnouncedSevereWeather(mapOf(SevereWeatherType.Thunderstorm to hours(3)), zagreb)

        val result = check(forecast(storm(3), step(6), storm(9)), announced)

        assertNull(result.alert)
        // Once the first run has passed, the later one is new.
        val later = check(forecast(step(6), storm(9)), result.announced, at = hours(4))
        assertEquals(hours(9), later.alert?.events?.single()?.startsAt)
    }

    @Test
    fun `a type no longer forecast is forgotten`() {
        val announced = AnnouncedSevereWeather(mapOf(SevereWeatherType.Thunderstorm to hours(3)), zagreb)

        assertEquals(SevereWeatherCheck(), check(forecast(step(3), step(6)), announced))
    }

    @Test
    fun `an event running on past the 12 hours is still recognized by a check that ran hours late`() {
        // The previous check saw the wind up to the end of its 12 hours.
        val announced = AnnouncedSevereWeather(mapOf(SevereWeatherType.StrongWind to hours(12)), zagreb)

        val result = check(forecast(gale(14), gale(17)), announced, at = hours(10))

        assertNull(result.alert)
        assertEquals(AnnouncedSevereWeather(mapOf(SevereWeatherType.StrongWind to hours(17)), zagreb), result.announced)
    }

    @Test
    fun `a check that ran late still announces a later event after a step without it`() {
        // The previous check announced the storm at 3, with a dry step at 6 and another storm at 9.
        val announced = AnnouncedSevereWeather(mapOf(SevereWeatherType.Thunderstorm to hours(3)), zagreb)

        val result = check(forecast(storm(9)), announced, at = hours(7))

        assertEquals(hours(9), result.alert?.events?.single()?.startsAt)
    }

    @Test
    fun `severe weather at another place is new`() {
        val announced = AnnouncedSevereWeather(mapOf(SevereWeatherType.Thunderstorm to hours(6)), split)

        assertEquals(hours(3), check(forecast(storm(3)), announced).alert?.events?.single()?.startsAt)
    }
}
