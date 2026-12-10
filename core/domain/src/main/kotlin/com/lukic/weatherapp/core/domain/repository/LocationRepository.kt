package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.LocationError
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    /** Resolves the device's current position and remembers it. Requires a location permission. */
    suspend fun getCurrentLocation(): DataResult<Coordinates, LocationError>

    /** The position [getCurrentLocation] last resolved, for work done while the app is closed; `null` until then. */
    val lastKnownLocation: Flow<Coordinates?>

    fun hasLocationPermission(): Boolean
}
