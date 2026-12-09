package com.lukic.weatherapp.core.datastore

import com.lukic.weatherapp.core.model.location.City
import kotlinx.coroutines.flow.Flow

/** The cities the user saved, stored on the device and included in backups. */
interface SavedCitiesDataSource {
    /** Saved cities, oldest first. */
    val savedCities: Flow<List<City>>

    /** Removes [city] when it is saved, otherwise saves it unless [maxCities] are already saved. */
    suspend fun toggle(city: City, maxCities: Int)

    /** Removes [city] when it is saved. */
    suspend fun remove(city: City)

    /**
     * Saves [city] back at [index] (or at the end when [index] is past it), e.g. to undo a removal.
     * Does nothing when the city is already saved or [maxCities] are saved.
     */
    suspend fun restore(city: City, index: Int, maxCities: Int)

    /** Moves the saved [city] to [toIndex] (or to the end when [toIndex] is past it); other cities keep their order. */
    suspend fun move(city: City, toIndex: Int)
}
