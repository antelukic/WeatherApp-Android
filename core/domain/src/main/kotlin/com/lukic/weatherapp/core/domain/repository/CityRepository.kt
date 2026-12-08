package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import kotlinx.coroutines.flow.Flow

/** Finding cities by name and remembering the ones the user picked. */
interface CityRepository {
    /** Cities whose name matches [query], best matches first; never two for the same place. */
    suspend fun searchCities(query: String): DataResult<List<City>, NetworkError>

    /** The cities the user picked most recently, newest first. */
    val recentCities: Flow<List<City>>

    /** Remembers [city] as picked now. */
    suspend fun addRecentCity(city: City)

    suspend fun removeRecentCity(city: City)

    suspend fun clearRecentCities()
}
