package com.lukic.weatherapp.core.network.datasource

import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.network.di.OpenWeatherApiKey
import com.lukic.weatherapp.core.network.ktor.safeGet
import com.lukic.weatherapp.core.network.model.NetworkCity
import io.ktor.client.HttpClient
import io.ktor.client.request.parameter
import javax.inject.Inject

internal class CityNetworkDataSourceImpl @Inject constructor(
    private val httpClient: HttpClient,
    @param:OpenWeatherApiKey private val apiKey: String,
) : CityNetworkDataSource {

    override suspend fun searchCities(query: String): DataResult<List<NetworkCity>, NetworkError> =
        httpClient.safeGet(GEOCODING_URL) {
            parameter("q", query)
            parameter("limit", MAX_RESULTS)
            parameter("appid", apiKey)
        }

    internal companion object {
        const val GEOCODING_URL = "https://api.openweathermap.org/geo/1.0/direct"

        /** The provider returns at most 5 matches. */
        const val MAX_RESULTS = 5
    }
}
