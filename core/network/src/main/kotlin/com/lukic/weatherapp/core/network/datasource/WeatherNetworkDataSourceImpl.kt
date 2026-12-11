package com.lukic.weatherapp.core.network.datasource

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.network.di.OpenWeatherApiKey
import com.lukic.weatherapp.core.network.ktor.safeGet
import com.lukic.weatherapp.core.network.model.NetworkCity
import com.lukic.weatherapp.core.network.model.NetworkCurrentWeather
import com.lukic.weatherapp.core.network.model.NetworkForecast
import com.lukic.weatherapp.core.network.model.NetworkUvIndex
import io.ktor.client.HttpClient
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.parameter
import javax.inject.Inject

internal class WeatherNetworkDataSourceImpl @Inject constructor(
    private val httpClient: HttpClient,
    @param:OpenWeatherApiKey private val apiKey: String,
) : WeatherNetworkDataSource {

    override suspend fun getCurrentWeather(coordinates: Coordinates): DataResult<NetworkCurrentWeather, NetworkError> =
        httpClient.safeGet(CURRENT_WEATHER_URL) { openWeatherQuery(coordinates) }

    override suspend fun getForecast(coordinates: Coordinates): DataResult<NetworkForecast, NetworkError> =
        httpClient.safeGet(FORECAST_URL) { openWeatherQuery(coordinates) }

    override suspend fun getUvIndex(coordinates: Coordinates): DataResult<NetworkUvIndex, NetworkError> =
        httpClient.safeGet(UV_INDEX_URL) {
            parameter("latitude", coordinates.latitude)
            parameter("longitude", coordinates.longitude)
        }

    // OpenWeatherMap's reverse geocoding: proper place names, where the weather response names the nearest of its
    // stations or neighbourhoods.
    override suspend fun getPlace(coordinates: Coordinates): DataResult<List<NetworkCity>, NetworkError> =
        httpClient.safeGet(REVERSE_GEOCODING_URL) {
            openWeatherQuery(coordinates)
            parameter("limit", 1)
        }

    private fun HttpRequestBuilder.openWeatherQuery(coordinates: Coordinates) {
        parameter("lat", coordinates.latitude)
        parameter("lon", coordinates.longitude)
        parameter("appid", apiKey)
    }

    internal companion object {
        const val CURRENT_WEATHER_URL = "https://api.openweathermap.org/data/2.5/weather"
        const val FORECAST_URL = "https://api.openweathermap.org/data/2.5/forecast"
        const val REVERSE_GEOCODING_URL = "https://api.openweathermap.org/geo/1.0/reverse"
        const val UV_INDEX_URL = "https://currentuvindex.com/api/v1/uvi"
    }
}
