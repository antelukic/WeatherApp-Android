package com.lukic.weatherapp.core.model.units

/** Unit-agnostic speed, stored in metres per second as delivered by the API. */
@JvmInline
value class Speed(val metersPerSecond: Double) {
    val kilometersPerHour: Double get() = metersPerSecond * KMH_PER_MS
    val milesPerHour: Double get() = metersPerSecond * MPH_PER_MS

    fun valueIn(unit: SpeedUnit): Double = when (unit) {
        SpeedUnit.KilometersPerHour -> kilometersPerHour
        SpeedUnit.MilesPerHour -> milesPerHour
    }

    private companion object {
        const val KMH_PER_MS = 3.6
        const val MPH_PER_MS = 2.236_936
    }
}

enum class SpeedUnit { KilometersPerHour, MilesPerHour }
