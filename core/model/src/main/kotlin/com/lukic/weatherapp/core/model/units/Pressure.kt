package com.lukic.weatherapp.core.model.units

/** Unit-agnostic atmospheric pressure, stored in hectopascals as delivered by the API. */
@JvmInline
value class Pressure(val hectopascals: Double) {
    val inchesOfMercury: Double get() = hectopascals * INHG_PER_HPA

    fun valueIn(unit: PressureUnit): Double = when (unit) {
        PressureUnit.Hectopascals -> hectopascals
        PressureUnit.InchesOfMercury -> inchesOfMercury
    }

    private companion object {
        const val INHG_PER_HPA = 0.029_529_983
    }
}

enum class PressureUnit { Hectopascals, InchesOfMercury }
