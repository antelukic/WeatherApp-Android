package com.lukic.weatherapp.feature.widget

import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.LocationWeather
import com.lukic.weatherapp.core.testing.WeatherTestData.celsius
import com.lukic.weatherapp.core.testing.WeatherTestData.currentWeather
import com.lukic.weatherapp.core.testing.WeatherTestData.hour
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetWeatherTest {

    // 14:00 in Zagreb.
    private val now = Instant.parse("2026-12-09T13:00:00Z")
    private val units = UnitPreferences.Metric

    private fun weather(fetchedAt: Instant = now, forecast: Forecast? = forecast()) =
        LocationWeather(current = currentWeather(temperature = 6.0, fetchedAt = fetchedAt), forecast = forecast)

    private fun forecast() = Forecast(
        hourly = (-1..7).map { step -> hour(now.plus(Duration.ofHours(3L * step)), temperature = 10.0 - step) },
        daily = emptyList(),
        utcOffset = ZoneOffset.ofHours(1),
    )

    @Test
    fun `without location access it asks for it, even with weather cached`() {
        assertEquals(WidgetWeather.NoLocationAccess, widgetWeather(false, weather(), units, now))
    }

    @Test
    fun `without a position or its weather it asks to open the app`() {
        assertEquals(WidgetWeather.NoLocation, widgetWeather(true, null, units, now))
    }

    @Test
    fun `ready weather has today's range and the next five steps`() {
        val ready = widgetWeather(true, weather(), units, now) as WidgetWeather.Ready

        // Steps at 17:00, 20:00 and 23:00 local are still today: 9°, 8°, 7°; now it's 6°.
        val today = checkNotNull(ready.today)
        assertEquals(celsius(6.0).kelvin, today.low.kelvin, DELTA)
        assertEquals(celsius(9.0).kelvin, today.high.kelvin, DELTA)
        assertEquals(WIDGET_HOURS, ready.hours.size)
        assertEquals(now.plus(Duration.ofHours(3)), ready.hours.first().time)
        assertEquals(units, ready.units)
    }

    @Test
    fun `without a forecast there's no range or hours`() {
        val ready = widgetWeather(true, weather(forecast = null), units, now) as WidgetWeather.Ready

        assertNull(ready.today)
        assertEquals(emptyList<Any>(), ready.hours)
    }

    @Test
    fun `the update time shows only once the weather is over an hour old`() {
        val hourOld = now.minus(Duration.ofHours(1))
        val older = hourOld.minusSeconds(1)

        assertNull((widgetWeather(true, weather(fetchedAt = hourOld), units, now) as WidgetWeather.Ready).updatedAt)
        assertEquals(
            older,
            (widgetWeather(true, weather(fetchedAt = older), units, now) as WidgetWeather.Ready).updatedAt,
        )
    }

    private companion object {
        const val DELTA = 1e-9
    }
}
