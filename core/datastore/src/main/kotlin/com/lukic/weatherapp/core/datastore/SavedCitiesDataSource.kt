package com.lukic.weatherapp.core.datastore

import com.lukic.weatherapp.core.model.location.City
import kotlinx.coroutines.flow.Flow

/** The cities the user saved, stored on the device and included in backups. */
interface SavedCitiesDataSource {
    /** Saved cities, oldest first. */
    val savedCities: Flow<List<City>>

    /**
     * Removes [city] when it is saved, otherwise saves it unless [maxCities] are already saved.
     *
     * @return whether [city] is saved afterwards.
     */
    suspend fun toggle(city: City, maxCities: Int): Boolean
}
