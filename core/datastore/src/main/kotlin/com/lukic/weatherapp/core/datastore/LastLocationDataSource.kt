package com.lukic.weatherapp.core.datastore

import com.lukic.weatherapp.core.model.location.Coordinates
import kotlinx.coroutines.flow.Flow

/** The device position the app last got while open, so background work knows where the user is. Not backed up. */
interface LastLocationDataSource {
    /** `null` until the app gets a position for the first time. */
    val lastLocation: Flow<Coordinates?>

    suspend fun setLastLocation(coordinates: Coordinates)
}
