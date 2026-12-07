package com.lukic.weatherapp.core.model

import com.lukic.weatherapp.core.model.weather.UvIndex
import com.lukic.weatherapp.core.model.weather.UvLevel
import org.junit.Assert.assertEquals
import org.junit.Test

class UvIndexTest {
    @Test
    fun `levels follow the WHO scale boundaries`() {
        assertEquals(UvLevel.Low, UvIndex(0.0).level)
        assertEquals(UvLevel.Low, UvIndex(2.9).level)
        assertEquals(UvLevel.Moderate, UvIndex(3.0).level)
        assertEquals(UvLevel.High, UvIndex(6.0).level)
        assertEquals(UvLevel.VeryHigh, UvIndex(8.0).level)
        assertEquals(UvLevel.Extreme, UvIndex(11.0).level)
    }
}
