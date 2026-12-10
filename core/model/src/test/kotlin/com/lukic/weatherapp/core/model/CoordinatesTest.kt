package com.lukic.weatherapp.core.model

import com.lukic.weatherapp.core.model.location.Coordinates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class CoordinatesTest {
    @Test
    fun `nearby positions share a cache key`() {
        assertEquals(
            Coordinates(43.50812, 16.44021).cacheKey,
            Coordinates(43.50799, 16.43998).cacheKey,
        )
    }

    @Test
    fun `distant positions get different cache keys`() {
        assertNotEquals(Coordinates(43.51, 16.44).cacheKey, Coordinates(45.81, 15.98).cacheKey)
    }

    @Test
    fun `negative coordinates are encoded`() {
        assertEquals("-3374_-7062", Coordinates(-33.7431, -70.6231).cacheKey)
    }

    @Test
    fun `distance between Zagreb and Split is about 260 km`() {
        val km = Coordinates(45.81, 15.98).distanceTo(Coordinates(43.51, 16.44)).kilometers

        assertEquals(258.0, km, 3.0)
    }

    @Test
    fun `distance to the same place is zero`() {
        assertEquals(0.0, Coordinates(45.81, 15.98).distanceTo(Coordinates(45.81, 15.98)).meters, 0.0)
    }
}
