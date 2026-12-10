package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RainSoonTest {

    private val zone = ZoneId.of("Europe/Zagreb")

    /** 12:00 in Zagreb. */
    private val now = Instant.parse("2026-12-10T11:00:00Z")

    private fun step(hoursFromNoon: Int, condition: WeatherCondition, chance: Int) = HourlyForecast(
        time = now.plusSeconds(hoursFromNoon * 3_600L),
        temperature = MorningSummaryTestData.celsius(5.0),
        condition = condition,
        isDay = true,
        precipitationChance = chance,
        isHeavyPrecipitation = false,
        windSpeed = Speed(3.0),
        windGust = null,
    )

    private fun forecast(vararg steps: HourlyForecast) =
        Forecast(hourly = steps.toList(), daily = emptyList(), utcOffset = ZoneOffset.ofHours(1))

    private val zagreb = Coordinates(45.81, 15.98)
    private val split = Coordinates(43.51, 16.44)

    private fun hours(hours: Int): Instant = now.plusSeconds(hours * 3_600L)

    private fun check(
        forecast: Forecast,
        announced: AnnouncedRain? = null,
        at: Instant = now,
        coordinates: Coordinates = zagreb,
    ) = checkRainSoon(
        place = "Zagreb",
        coordinates = coordinates,
        forecast = forecast,
        now = at,
        zone = zone,
        announced = announced,
    )

    @Test
    fun `rain likely in the next step is announced with its time and chance, up to the end of the spell`() {
        val result = check(
            forecast(
                step(3, WeatherCondition.Rain, 70),
                step(6, WeatherCondition.Drizzle, 60),
                step(9, WeatherCondition.Cloudy, 20),
                step(12, WeatherCondition.Rain, 90),
            ),
        )

        assertEquals(RainSoonAlert("Zagreb", Precipitation.Rain, startsAt = hours(3), chance = 70), result.alert)
        assertEquals(AnnouncedRain(until = hours(6), coordinates = zagreb), result.announced)
    }

    @Test
    fun `a dry or unlikely next step announces nothing and forgets the announced spell`() {
        val announced = AnnouncedRain(until = now, coordinates = zagreb)

        listOf(
            forecast(step(3, WeatherCondition.Cloudy, 0), step(6, WeatherCondition.Rain, 90)),
            forecast(step(3, WeatherCondition.Rain, 49)),
            forecast(),
        ).forEach { assertEquals(RainSoonCheck(), check(it, announced)) }
    }

    @Test
    fun `past steps are ignored`() {
        val result = check(forecast(step(-3, WeatherCondition.Rain, 90), step(3, WeatherCondition.Clear, 0)))

        assertEquals(RainSoonCheck(), result)
    }

    @Test
    fun `every wet condition counts, and snow and sleet are named`() {
        listOf(WeatherCondition.Drizzle, WeatherCondition.Rain, WeatherCondition.Thunderstorm).forEach {
            assertEquals(Precipitation.Rain, check(forecast(step(3, it, 50))).alert?.precipitation)
        }
        assertEquals(Precipitation.Snow, check(forecast(step(3, WeatherCondition.Snow, 50))).alert?.precipitation)
        assertEquals(Precipitation.Sleet, check(forecast(step(3, WeatherCondition.Sleet, 50))).alert?.precipitation)
    }

    @Test
    fun `a spell already announced isn't announced again, and its end follows the forecast`() {
        val result = check(
            forecast(step(3, WeatherCondition.Rain, 80), step(6, WeatherCondition.Rain, 80)),
            announced = AnnouncedRain(until = hours(3), coordinates = zagreb),
        )

        assertEquals(RainSoonCheck(announced = AnnouncedRain(until = hours(6), coordinates = zagreb)), result)
    }

    @Test
    fun `a check that ran late still recognizes the announced spell`() {
        // Announced until 12:00; the checks at 15:00 and earlier were held back, so 15:00 was never seen.
        val result = check(
            forecast(step(6, WeatherCondition.Rain, 80)),
            announced = AnnouncedRain(until = now, coordinates = zagreb),
            at = hours(5),
        )

        assertEquals(null, result.alert)
    }

    @Test
    fun `a spell announced long ago doesn't hide new rain`() {
        val result = check(
            forecast(step(3, WeatherCondition.Rain, 80)),
            announced = AnnouncedRain(until = hours(-7), coordinates = zagreb),
        )

        assertEquals(hours(3), result.alert?.startsAt)
    }

    @Test
    fun `rain at another place is a new spell`() {
        val result = check(
            forecast(step(3, WeatherCondition.Rain, 80)),
            announced = AnnouncedRain(until = hours(3), coordinates = split),
        )

        assertEquals(hours(3), result.alert?.startsAt)
        assertEquals(AnnouncedRain(until = hours(3), coordinates = zagreb), result.announced)
    }

    @Test
    fun `rain starting at night is never announced, and is remembered so the morning doesn't announce it`() {
        val night = Instant.parse("2026-12-10T22:30:00Z") // 23:30 in Zagreb
        val rainFromOne = forecast(
            nightStep("2026-12-11T00:00:00Z"),
            nightStep("2026-12-11T03:00:00Z"),
            nightStep("2026-12-11T06:00:00Z"), // 7:00 in Zagreb
        )

        val atNight = check(rainFromOne, at = night)
        assertEquals(null, atNight.alert)
        assertEquals(Instant.parse("2026-12-11T06:00:00Z"), atNight.announced?.until)

        val morning = check(
            forecast(nightStep("2026-12-11T06:00:00Z")),
            announced = atNight.announced,
            at = Instant.parse("2026-12-11T05:30:00Z"), // 6:30, still quiet
        )
        assertEquals(null, morning.alert)
    }

    @Test
    fun `rain starting after 7 00 is left for the morning`() {
        val night = Instant.parse("2026-12-11T03:30:00Z") // 4:30 in Zagreb
        val rainAtTen = forecast(nightStep("2026-12-11T09:00:00Z"))

        assertEquals(RainSoonCheck(), check(rainAtTen, at = night))
        assertEquals(
            Instant.parse("2026-12-11T09:00:00Z"),
            check(rainAtTen, at = Instant.parse("2026-12-11T06:30:00Z")).alert?.startsAt,
        )
    }

    private fun nightStep(time: String) = HourlyForecast(
        time = Instant.parse(time),
        temperature = MorningSummaryTestData.celsius(2.0),
        condition = WeatherCondition.Rain,
        isDay = false,
        precipitationChance = 80,
        isHeavyPrecipitation = false,
        windSpeed = Speed(3.0),
        windGust = null,
    )

    @Test
    fun `quiet time is 22 00 to 7 00`() {
        assertTrue(isQuietTime(LocalTime.of(22, 0)))
        assertTrue(isQuietTime(LocalTime.of(3, 0)))
        assertTrue(isQuietTime(LocalTime.of(6, 59)))
        assertFalse(isQuietTime(LocalTime.of(7, 0)))
        assertFalse(isQuietTime(LocalTime.of(21, 59)))
    }

    @Test
    fun `a failed check is retried twice, other results never`() {
        assertTrue(shouldRetryCheck(SendResult.Failed, runAttemptCount = 0))
        assertTrue(shouldRetryCheck(SendResult.Failed, runAttemptCount = 1))
        assertFalse(shouldRetryCheck(SendResult.Failed, runAttemptCount = 2))
        assertFalse(shouldRetryCheck(SendResult.Skipped, runAttemptCount = 0))
        assertFalse(shouldRetryCheck(SendResult.Sent, runAttemptCount = 0))
    }
}
