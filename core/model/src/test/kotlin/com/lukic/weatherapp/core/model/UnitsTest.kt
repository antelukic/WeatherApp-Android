package com.lukic.weatherapp.core.model

import com.lukic.weatherapp.core.model.units.Distance
import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.Pressure
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class UnitsTest {
    @Test
    fun `temperature converts from kelvin`() {
        val temperature = Temperature(kelvin = 293.15)
        assertEquals(20.0, temperature.valueIn(TemperatureUnit.Celsius), DELTA)
        assertEquals(68.0, temperature.valueIn(TemperatureUnit.Fahrenheit), DELTA)
    }

    @Test
    fun `speed converts from metres per second`() {
        val speed = Speed(metersPerSecond = 10.0)
        assertEquals(36.0, speed.valueIn(SpeedUnit.KilometersPerHour), DELTA)
        assertEquals(22.369, speed.valueIn(SpeedUnit.MilesPerHour), 0.001)
    }

    @Test
    fun `distance converts from metres`() {
        val distance = Distance(meters = 1_609.344)
        assertEquals(1.609, distance.valueIn(DistanceUnit.Kilometers), 0.001)
        assertEquals(1.0, distance.valueIn(DistanceUnit.Miles), DELTA)
    }

    @Test
    fun `pressure converts from hectopascals`() {
        val pressure = Pressure(hectopascals = 1013.25)
        assertEquals(1013.25, pressure.valueIn(PressureUnit.Hectopascals), DELTA)
        assertEquals(29.92, pressure.valueIn(PressureUnit.InchesOfMercury), 0.01)
    }

    private companion object {
        const val DELTA = 1e-9
    }
}
