package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.LocationError

interface LocationRepository {
    /** Resolves the device's current position. Requires a location permission. */
    suspend fun getCurrentLocation(): DataResult<Coordinates, LocationError>
}
