package com.lukic.weatherapp.core.network.datasource

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.network.model.NetworkCity
import com.lukic.weatherapp.core.network.model.NetworkCurrentWeather
import com.lukic.weatherapp.core.network.model.NetworkForecast
import com.lukic.weatherapp.core.network.model.NetworkUvIndex

interface WeatherNetworkDataSource {
    suspend fun getCurrentWeather(coordinates: Coordinates): DataResult<NetworkCurrentWeather, NetworkError>

    suspend fun getForecast(coordinates: Coordinates): DataResult<NetworkForecast, NetworkError>

    suspend fun getUvIndex(coordinates: Coordinates): DataResult<NetworkUvIndex, NetworkError>

    /** The place at [coordinates] (empty when there's none, e.g. at sea), for naming the current location. */
    suspend fun getPlace(coordinates: Coordinates): DataResult<List<NetworkCity>, NetworkError>
}
