package com.lukic.weatherapp.core.model.units

/** Unit-agnostic temperature, stored in Kelvin as delivered by the API. */
@JvmInline
value class Temperature(val kelvin: Double) {
    val celsius: Double get() = kelvin - KELVIN_OFFSET
    val fahrenheit: Double get() = celsius * FAHRENHEIT_SCALE + FAHRENHEIT_OFFSET

    fun valueIn(unit: TemperatureUnit): Double = when (unit) {
        TemperatureUnit.Celsius -> celsius
        TemperatureUnit.Fahrenheit -> fahrenheit
    }

    private companion object {
        const val KELVIN_OFFSET = 273.15
        const val FAHRENHEIT_SCALE = 9.0 / 5.0
        const val FAHRENHEIT_OFFSET = 32.0
    }
}

enum class TemperatureUnit { Celsius, Fahrenheit }
