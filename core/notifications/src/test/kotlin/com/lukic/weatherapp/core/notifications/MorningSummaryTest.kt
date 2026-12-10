package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class MorningSummaryTest {

    private val now = MorningSummaryTestData.current.observedAt
    private val offset = MorningSummaryTestData.current.utcOffset
    private val current = MorningSummaryTestData.current

    private fun step(utc: String, celsius: Double, chance: Int) = HourlyForecast(
        time = Instant.parse(utc),
        temperature = MorningSummaryTestData.celsius(celsius),
        condition = WeatherCondition.Cloudy,
        isDay = true,
        precipitationChance = chance,
        isHeavyPrecipitation = false,
        windSpeed = Speed(3.0),
        windGust = null,
    )

    @Test
    fun `the range and chance of rain cover now and the steps left today, in the location's time`() {
        val forecast = Forecast(
            hourly = listOf(
                step("2026-12-09T03:00:00Z", celsius = -5.0, chance = 90), // already past
                step("2026-12-09T09:00:00Z", celsius = 8.0, chance = 20),
                step("2026-12-09T12:00:00Z", celsius = 11.0, chance = 40),
                step("2026-12-09T21:00:00Z", celsius = 2.0, chance = 10), // 22:00 local, still today
                step("2026-12-09T23:00:00Z", celsius = -1.0, chance = 80), // 00:00 local, tomorrow
            ),
            daily = emptyList(),
            utcOffset = offset,
        )

        assertEquals(
            MorningSummary(
                place = "Zagreb",
                temperature = MorningSummaryTestData.celsius(4.0),
                condition = WeatherCondition.PartlyCloudy,
                low = MorningSummaryTestData.celsius(2.0),
                high = MorningSummaryTestData.celsius(11.0),
                precipitationChance = 40,
            ),
            morningSummary(current, forecast, now),
        )
    }

    @Test
    fun `with no steps left today the range is the current temperature and there's no chance of rain`() {
        val forecast = Forecast(hourly = emptyList(), daily = emptyList(), utcOffset = offset)

        val summary = morningSummary(current, forecast, now)

        assertEquals(MorningSummaryTestData.celsius(4.0), summary.low)
        assertEquals(MorningSummaryTestData.celsius(4.0), summary.high)
        assertEquals(0, summary.precipitationChance)
    }
}
