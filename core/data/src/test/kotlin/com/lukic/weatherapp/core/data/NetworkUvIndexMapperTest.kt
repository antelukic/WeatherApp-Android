package com.lukic.weatherapp.core.data

import com.lukic.weatherapp.core.data.mapper.valueAt
import com.lukic.weatherapp.core.network.model.NetworkUvIndex
import com.lukic.weatherapp.core.network.model.NetworkUvReading
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class NetworkUvIndexMapperTest {

    private val uv = NetworkUvIndex(
        now = NetworkUvReading(time = "2026-12-11T10:00:00Z", uvi = 0.8),
        forecast = listOf(
            NetworkUvReading(time = "2026-12-11T11:00:00Z", uvi = 1.0),
            NetworkUvReading(time = "2026-12-11T12:00:00Z", uvi = 0.9),
            NetworkUvReading(time = "2026-12-11T13:00:00Z", uvi = 0.3),
        ),
    )

    @Test
    fun `on the hour it is that hour's reading`() {
        assertEquals(1.0, uv.valueAt(Instant.parse("2026-12-11T11:00:00Z")), 0.0)
    }

    @Test
    fun `between hours it is blended by the minute`() {
        assertEquals(0.9, uv.valueAt(Instant.parse("2026-12-11T10:30:00Z")), 0.0)
        assertEquals(0.5, uv.valueAt(Instant.parse("2026-12-11T12:40:00Z")), 0.0)
    }

    @Test
    fun `the result is rounded to one decimal`() {
        // 0.8 + 0.2 * 10 / 60 = 0.833...
        assertEquals(0.8, uv.valueAt(Instant.parse("2026-12-11T10:10:00Z")), 0.0)
    }

    @Test
    fun `outside the readings it is the nearest reading`() {
        assertEquals(0.8, uv.valueAt(Instant.parse("2026-12-11T09:45:00Z")), 0.0)
        assertEquals(0.3, uv.valueAt(Instant.parse("2026-12-11T15:00:00Z")), 0.0)
    }

    @Test
    fun `readings without a valid time are skipped`() {
        val partial = uv.copy(forecast = uv.forecast + NetworkUvReading(time = "not a time", uvi = 9.0))

        assertEquals(0.3, partial.valueAt(Instant.parse("2026-12-11T15:00:00Z")), 0.0)
    }

    @Test
    fun `without any timed reading it is the current reading`() {
        val untimed = NetworkUvIndex(now = NetworkUvReading(uvi = 5.4))

        assertEquals(5.4, untimed.valueAt(Instant.parse("2026-12-11T15:00:00Z")), 0.0)
    }

    @Test
    fun `negative readings read as zero`() {
        val odd = NetworkUvIndex(now = NetworkUvReading(time = "2026-12-11T10:00:00Z", uvi = -0.2))

        assertEquals(0.0, odd.valueAt(Instant.parse("2026-12-11T10:30:00Z")), 0.0)
    }
}
