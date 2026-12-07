package com.lukic.weatherapp.core.model.units

/** Unit-agnostic distance, stored in metres as delivered by the API. */
@JvmInline
value class Distance(val meters: Double) {
    val kilometers: Double get() = meters / METERS_PER_KILOMETER
    val miles: Double get() = meters / METERS_PER_MILE

    fun valueIn(unit: DistanceUnit): Double = when (unit) {
        DistanceUnit.Kilometers -> kilometers
        DistanceUnit.Miles -> miles
    }

    private companion object {
        const val METERS_PER_KILOMETER = 1_000.0
        const val METERS_PER_MILE = 1_609.344
    }
}

enum class DistanceUnit { Kilometers, Miles }
