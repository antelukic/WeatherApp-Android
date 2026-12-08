package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.EmptyResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast
import kotlinx.coroutines.flow.Flow

/**
 * Offline-first access to weather data: the local cache is the single source of truth,
 * [refreshWeather] updates it from the network.
 */
interface WeatherRepository {
    /** Emits the cached current weather for [coordinates], or `null` if nothing is cached yet. */
    fun observeCurrentWeather(coordinates: Coordinates): Flow<CurrentWeather?>

    /** Emits the cached forecast for [coordinates], or `null` if nothing is cached yet. */
    fun observeForecast(coordinates: Coordinates): Flow<Forecast?>

    /**
     * Fetches fresh current weather and forecast for [coordinates] into the cache. Unless [force] is set,
     * the network is skipped while the cached data is still fresh. If only the forecast fails, the new
     * current weather is still stored and the error is returned.
     */
    suspend fun refreshWeather(coordinates: Coordinates, force: Boolean): EmptyResult<NetworkError>
}
