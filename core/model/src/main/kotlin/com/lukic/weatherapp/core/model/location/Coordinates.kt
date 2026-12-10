package com.lukic.weatherapp.core.model.location

import com.lukic.weatherapp.core.model.units.Distance
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

/** A geographic position in decimal degrees. */
data class Coordinates(val latitude: Double, val longitude: Double) {
    /**
     * A stable cache key for this position, rounded to two decimal places (~1 km),
     * so that small GPS jitter maps to the same cached forecast.
     */
    val cacheKey: String
        get() = "${(latitude * KEY_PRECISION).roundToInt()}_${(longitude * KEY_PRECISION).roundToInt()}"

    /** Great-circle distance to [other], treating the Earth as a sphere (well within 1% for any two places). */
    fun distanceTo(other: Coordinates): Distance {
        val lat1 = Math.toRadians(latitude)
        val lat2 = Math.toRadians(other.latitude)
        val dLat = lat2 - lat1
        val dLon = Math.toRadians(other.longitude - longitude)
        val a = sin(dLat / 2).pow(2) + cos(lat1) * cos(lat2) * sin(dLon / 2).pow(2)
        return Distance(2 * EARTH_RADIUS_METERS * asin(sqrt(a)))
    }

    private companion object {
        const val KEY_PRECISION = 100
        const val EARTH_RADIUS_METERS = 6_371_000.0
    }
}
