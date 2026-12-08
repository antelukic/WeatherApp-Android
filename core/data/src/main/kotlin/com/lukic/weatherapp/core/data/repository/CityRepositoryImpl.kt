package com.lukic.weatherapp.core.data.repository

import com.lukic.weatherapp.core.data.mapper.asExternalModel
import com.lukic.weatherapp.core.database.dao.RecentCityDao
import com.lukic.weatherapp.core.database.entity.asEntity
import com.lukic.weatherapp.core.database.entity.asExternalModel
import com.lukic.weatherapp.core.domain.repository.CityRepository
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.network.datasource.CityNetworkDataSource
import java.time.Clock
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class CityRepositoryImpl @Inject constructor(
    private val networkDataSource: CityNetworkDataSource,
    private val recentCityDao: RecentCityDao,
    private val clock: Clock,
) : CityRepository {

    override suspend fun searchCities(query: String): DataResult<List<City>, NetworkError> =
        when (val result = networkDataSource.searchCities(query)) {
            is DataResult.Success -> {
                // The language tag has the modern ISO 639 code ("he"), unlike Locale.language ("iw" on Android).
                val language = Locale.getDefault().toLanguageTag().substringBefore('-')
                val cities = result.data
                    .map { it.asExternalModel(language) }
                    // The provider can return the same place twice (e.g. a city and its municipality). Entries
                    // in the same ~1 km area show the same weather, and identically named entries can't be told
                    // apart, so keep only the best match of each.
                    .distinctBy { it.coordinates.cacheKey }
                    .distinctBy { Triple(it.name, it.state, it.countryCode) }
                DataResult.Success(cities)
            }

            is DataResult.Failure -> result
        }

    override val recentCities: Flow<List<City>> =
        recentCityDao.observe().map { cities -> cities.map { it.asExternalModel() } }

    override suspend fun addRecentCity(city: City) =
        recentCityDao.add(city.asEntity(pickedAtEpochMillis = clock.millis()), keep = MAX_RECENT_CITIES)

    override suspend fun removeRecentCity(city: City) = recentCityDao.delete(city.coordinates.cacheKey)

    override suspend fun clearRecentCities() = recentCityDao.deleteAll()

    private companion object {
        const val MAX_RECENT_CITIES = 5
    }
}
