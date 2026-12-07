package com.lukic.weatherapp.core.data

import com.lukic.weatherapp.core.data.location.isWithinMaxAge
import java.time.Duration
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationAgeTest {

    private val maxAge = Duration.ofHours(1)
    private val now = Duration.ofHours(10).toNanos()

    @Test
    fun `a fix younger than the limit is accepted`() {
        assertTrue(isWithinMaxAge(now - Duration.ofMinutes(59).toNanos(), now, maxAge))
    }

    @Test
    fun `a fix exactly at the limit is accepted`() {
        assertTrue(isWithinMaxAge(now - maxAge.toNanos(), now, maxAge))
    }

    @Test
    fun `a fix older than the limit is rejected`() {
        assertFalse(isWithinMaxAge(now - Duration.ofMinutes(61).toNanos(), now, maxAge))
    }
}
