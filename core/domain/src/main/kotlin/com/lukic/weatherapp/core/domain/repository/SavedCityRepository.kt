package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.location.City
import kotlinx.coroutines.flow.Flow

/** The cities the user saved to see next to their current location. */
interface SavedCityRepository {
    /** Saved cities, oldest first. */
    val savedCities: Flow<List<City>>

    /** Removes [city] when it is saved, otherwise saves it unless [MAX_SAVED_CITIES] are already saved. */
    suspend fun toggleCity(city: City)

    /** Removes [city] when it is saved. */
    suspend fun removeCity(city: City)

    /** Saves [city] back at [index], e.g. to undo a removal; does nothing when it is saved or the limit is reached. */
    suspend fun restoreCity(city: City, index: Int)

    /** Moves the saved [city] to [toIndex], which is also its place among home's pages. */
    suspend fun moveCity(city: City, toIndex: Int)

    companion object {
        /** Each saved city is refreshed with its own API calls; the cap keeps refreshes within the API's limits. */
        const val MAX_SAVED_CITIES = 10
    }
}
