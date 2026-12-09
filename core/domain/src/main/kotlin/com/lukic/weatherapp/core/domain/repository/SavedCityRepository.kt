package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.location.City
import kotlinx.coroutines.flow.Flow

/** The cities the user saved to see next to their current location. */
interface SavedCityRepository {
    /** Saved cities, oldest first. */
    val savedCities: Flow<List<City>>

    /**
     * Removes [city] when it is saved, otherwise saves it unless [MAX_SAVED_CITIES] are already saved.
     *
     * @return whether [city] is saved afterwards.
     */
    suspend fun toggleCity(city: City): Boolean

    companion object {
        /** Each saved city is refreshed with its own API calls; the cap keeps refreshes within the API's limits. */
        const val MAX_SAVED_CITIES = 10
    }
}
