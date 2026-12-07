package com.lukic.weatherapp.core.data.repository

import com.lukic.weatherapp.core.data.mapper.asExternalModel
import com.lukic.weatherapp.core.database.dao.CurrentWeatherDao
import com.lukic.weatherapp.core.database.entity.asEntity
import com.lukic.weatherapp.core.database.entity.asExternalModel
import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.EmptyResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.network.datasource.WeatherNetworkDataSource
import java.time.Clock
import java.time.Duration
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class OfflineFirstWeatherRepository @Inject constructor(
    private val networkDataSource: WeatherNetworkDataSource,
    private val currentWeatherDao: CurrentWeatherDao,
    private val clock: Clock,
) : WeatherRepository {

    override fun observeCurrentWeather(coordinates: Coordinates): Flow<CurrentWeather?> =
        currentWeatherDao.observe(coordinates.cacheKey)
            .map { entity -> entity?.asExternalModel() }
            .distinctUntilChanged()

    override suspend fun refreshCurrentWeather(coordinates: Coordinates, force: Boolean): EmptyResult<NetworkError> {
        val locationKey = coordinates.cacheKey
        if (!force && isFresh(locationKey)) return DataResult.Success(Unit)

        return coroutineScope {
            // UV comes from a separate, non-essential source: fetch it in parallel and ignore its failures.
            val uvIndex = async { networkDataSource.getUvIndex(coordinates) }
            when (val weather = networkDataSource.getCurrentWeather(coordinates)) {
                is DataResult.Failure -> {
                    uvIndex.cancel()
                    weather
                }

                is DataResult.Success -> {
                    val uvi = (uvIndex.await() as? DataResult.Success)?.data?.now?.uvi
                    val now = clock.instant()
                    val model = weather.data.asExternalModel(uvIndex = uvi, fetchedAt = now)
                    currentWeatherDao.upsert(model.asEntity(locationKey))
                    // Every visited ~1 km area gets its own row; drop the ones nobody has looked at lately.
                    currentWeatherDao.deleteFetchedBefore(now.minus(CACHE_MAX_AGE).toEpochMilli())
                    DataResult.Success(Unit)
                }
            }
        }
    }

    private suspend fun isFresh(locationKey: String): Boolean {
        val fetchedAt = currentWeatherDao.getFetchedAt(locationKey) ?: return false
        return clock.millis() - fetchedAt < CACHE_TTL.toMillis()
    }

    internal companion object {
        /** The network is skipped while cached data is younger than this. */
        val CACHE_TTL: Duration = Duration.ofMinutes(10)

        /** Cached locations not fetched for this long are deleted. */
        val CACHE_MAX_AGE: Duration = Duration.ofHours(24)
    }
}
