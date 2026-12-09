package com.lukic.weatherapp.core.model.units

/** Unit-agnostic speed, stored in metres per second as delivered by the API. */
@JvmInline
value class Speed(val metersPerSecond: Double) {
    val kilometersPerHour: Double get() = metersPerSecond * KMH_PER_MS
    val milesPerHour: Double get() = metersPerSecond * MPH_PER_MS
    val knots: Double get() = metersPerSecond * KNOTS_PER_MS

    fun valueIn(unit: SpeedUnit): Double = when (unit) {
        SpeedUnit.KilometersPerHour -> kilometersPerHour
        SpeedUnit.MilesPerHour -> milesPerHour
        SpeedUnit.MetersPerSecond -> metersPerSecond
        SpeedUnit.Knots -> knots
    }

    private companion object {
        const val KMH_PER_MS = 3.6
        const val MPH_PER_MS = 2.236_936
        const val KNOTS_PER_MS = 1.943_844
    }
}

enum class SpeedUnit { KilometersPerHour, MilesPerHour, MetersPerSecond, Knots }
