package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.EmptyResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import kotlinx.coroutines.flow.Flow

/**
 * Offline-first access to weather data: the local cache is the single source of truth,
 * [refreshCurrentWeather] updates it from the network.
 */
interface WeatherRepository {
    /** Emits the cached current weather for [coordinates], or `null` if nothing is cached yet. */
    fun observeCurrentWeather(coordinates: Coordinates): Flow<CurrentWeather?>

    /**
     * Fetches fresh data for [coordinates] into the cache. Unless [force] is set, the network
     * is skipped while the cached data is still fresh.
     */
    suspend fun refreshCurrentWeather(coordinates: Coordinates, force: Boolean): EmptyResult<NetworkError>
}
