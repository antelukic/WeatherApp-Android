package com.lukic.weatherapp.core.data

import com.lukic.weatherapp.core.data.units.unitPreferencesFor
import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.units.UnitPreferences
import org.junit.Assert.assertEquals
import org.junit.Test

class UnitSystemTest {
    @Test
    fun `metric countries use metric units`() {
        assertEquals(UnitPreferences.Metric, unitPreferencesFor(countryCode = "HR", prefersFahrenheit = false))
    }

    @Test
    fun `united states uses imperial units`() {
        assertEquals(
            UnitPreferences(
                temperature = TemperatureUnit.Fahrenheit,
                speed = SpeedUnit.MilesPerHour,
                distance = DistanceUnit.Miles,
                pressure = PressureUnit.InchesOfMercury,
            ),
            unitPreferencesFor(countryCode = "us", prefersFahrenheit = true),
        )
    }

    @Test
    fun `united kingdom uses miles with celsius and hectopascals`() {
        assertEquals(
            UnitPreferences(
                temperature = TemperatureUnit.Celsius,
                speed = SpeedUnit.MilesPerHour,
                distance = DistanceUnit.Miles,
                pressure = PressureUnit.Hectopascals,
            ),
            unitPreferencesFor(countryCode = "GB", prefersFahrenheit = false),
        )
    }

    @Test
    fun `temperature follows the user's regional preference`() {
        assertEquals(
            TemperatureUnit.Fahrenheit,
            unitPreferencesFor(countryCode = "DE", prefersFahrenheit = true).temperature,
        )
    }
}
