package com.lukic.weatherapp.core.network.datasource

import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.network.model.NetworkCity

interface CityNetworkDataSource {
    /** Cities whose name matches [query], best matches first. */
    suspend fun searchCities(query: String): DataResult<List<NetworkCity>, NetworkError>
}
