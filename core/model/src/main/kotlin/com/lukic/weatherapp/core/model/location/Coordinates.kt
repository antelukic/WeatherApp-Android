package com.lukic.weatherapp.core.model.location

import kotlin.math.roundToInt

/** A geographic position in decimal degrees. */
data class Coordinates(val latitude: Double, val longitude: Double) {
    /**
     * A stable cache key for this position, rounded to two decimal places (~1 km),
     * so that small GPS jitter maps to the same cached forecast.
     */
    val cacheKey: String
        get() = "${(latitude * KEY_PRECISION).roundToInt()}_${(longitude * KEY_PRECISION).roundToInt()}"

    private companion object {
        const val KEY_PRECISION = 100
    }
}
