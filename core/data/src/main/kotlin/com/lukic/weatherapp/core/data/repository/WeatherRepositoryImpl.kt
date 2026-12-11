package com.lukic.weatherapp.core.data.repository

import com.lukic.weatherapp.core.data.forecast.forecastFrom
import com.lukic.weatherapp.core.data.mapper.asExternalModel
import com.lukic.weatherapp.core.data.mapper.asHourlyForecasts
import com.lukic.weatherapp.core.data.mapper.deviceLanguage
import com.lukic.weatherapp.core.data.mapper.localName
import com.lukic.weatherapp.core.data.mapper.utcOffset
import com.lukic.weatherapp.core.data.mapper.valueAt
import com.lukic.weatherapp.core.database.dao.CurrentWeatherDao
import com.lukic.weatherapp.core.database.dao.ForecastDao
import com.lukic.weatherapp.core.database.entity.asEntity
import com.lukic.weatherapp.core.database.entity.asExternalModel
import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.EmptyResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.network.datasource.WeatherNetworkDataSource
import com.lukic.weatherapp.core.network.model.NetworkCity
import com.lukic.weatherapp.core.network.model.NetworkCurrentWeather
import com.lukic.weatherapp.core.network.model.NetworkForecast
import com.lukic.weatherapp.core.network.model.NetworkUvIndex
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** One per app, so refreshes from the screens and from background checks never download in parallel. */
@Singleton
internal class WeatherRepositoryImpl @Inject constructor(
    private val networkDataSource: WeatherNetworkDataSource,
    private val currentWeatherDao: CurrentWeatherDao,
    private val forecastDao: ForecastDao,
    private val clock: Clock,
) : WeatherRepository {

    /**
     * One refresh at a time: when the rain-soon and severe weather checks (or a screen) refresh together, the later
     * one finds the weather fresh instead of downloading it again.
     */
    private val refreshMutex = Mutex()

    override fun observeCurrentWeather(coordinates: Coordinates): Flow<CurrentWeather?> =
        currentWeatherDao.observe(coordinates.cacheKey)
            .map { entity -> entity?.asExternalModel() }
            .distinctUntilChanged()

    // The hourly and daily views are derived when read, so cached data stays correct as time passes.
    override fun observeForecast(coordinates: Coordinates): Flow<Forecast?> = forecastDao.observe(coordinates.cacheKey)
        .map { entities ->
            entities.firstOrNull()?.let { first ->
                forecastFrom(
                    steps = entities.map { it.asExternalModel() },
                    utcOffset = ZoneOffset.ofTotalSeconds(first.utcOffsetSeconds),
                    now = clock.instant(),
                )
            }
        }
        .distinctUntilChanged()

    override suspend fun refreshWeather(coordinates: Coordinates, force: Boolean): EmptyResult<NetworkError> {
        val locationKey = coordinates.cacheKey
        // Read once, so the freshness check and the saved place name agree even if the language changes meanwhile.
        val language = deviceLanguage()
        return refreshMutex.withLock {
            if (!force && isFresh(locationKey, language)) {
                DataResult.Success(Unit)
            } else {
                download(coordinates, locationKey, language)
            }
        }
    }

    private suspend fun download(
        coordinates: Coordinates,
        locationKey: String,
        language: String,
    ): EmptyResult<NetworkError> = coroutineScope {
        // UV (a separate, non-essential source), the place's name and the forecast are fetched in parallel.
        val uvIndex = async { networkDataSource.getUvIndex(coordinates) }
        val place = async { networkDataSource.getPlace(coordinates) }
        val forecast = async { networkDataSource.getForecast(coordinates) }
        when (val weather = networkDataSource.getCurrentWeather(coordinates)) {
            is DataResult.Failure -> {
                uvIndex.cancel()
                place.cancel()
                forecast.cancel()
                weather
            }

            is DataResult.Success -> {
                val now = clock.instant()
                val current = weather.data.withExtras(uvIndex.await(), place.await(), now, language)
                currentWeatherDao.upsert(current.asEntity(locationKey, language))
                // A failed forecast keeps the previously cached one; the error is still reported.
                val forecastResult = forecast.await()
                if (forecastResult is DataResult.Success) saveForecast(forecastResult.data, locationKey, now)
                deleteStaleLocations(now)
                forecastResult as? DataResult.Failure ?: DataResult.Success(Unit)
            }
        }
    }

    /** The current weather with the UV index and the place's name in [language], from their own sources. */
    private fun NetworkCurrentWeather.withExtras(
        uvIndex: DataResult<NetworkUvIndex, NetworkError>,
        place: DataResult<List<NetworkCity>, NetworkError>,
        now: Instant,
        language: String,
    ): CurrentWeather {
        // The UV index at the moment of the download, like the rest of the current weather.
        val uvi = (uvIndex as? DataResult.Success)?.data?.valueAt(now)
        // Without a place (failed lookup, or none there) the weather response's own name is used.
        val placeName = (place as? DataResult.Success)?.data?.firstOrNull()?.localName(language)
        return asExternalModel(uvIndex = uvi, fetchedAt = now, placeName = placeName)
    }

    private suspend fun saveForecast(forecast: NetworkForecast, locationKey: String, now: Instant) {
        val utcOffset = forecast.utcOffset
        forecastDao.replace(
            locationKey = locationKey,
            entries = forecast.asHourlyForecasts().map { it.asEntity(locationKey, utcOffset, fetchedAt = now) },
        )
    }

    // Every visited ~1 km area gets its own rows; drop the ones nobody has looked at lately.
    private suspend fun deleteStaleLocations(now: Instant) {
        val cutoff = now.minus(CACHE_MAX_AGE).toEpochMilli()
        currentWeatherDao.deleteFetchedBefore(cutoff)
        forecastDao.deleteFetchedBefore(cutoff)
    }

    /**
     * Fresh only when both the current weather and the forecast were fetched within [CACHE_TTL], and the place
     * name is in the app's current [language] (after a language change the name follows on the next refresh).
     */
    private suspend fun isFresh(locationKey: String, language: String): Boolean {
        val fetchedAt = listOf(currentWeatherDao.getFetchedAt(locationKey), forecastDao.getFetchedAt(locationKey))
        return fetchedAt.all { it != null && clock.millis() - it < CACHE_TTL.toMillis() } &&
            currentWeatherDao.getLanguage(locationKey) == language
    }

    internal companion object {
        /** The network is skipped while cached data is younger than this. */
        val CACHE_TTL: Duration = Duration.ofMinutes(10)

        /** Cached locations not fetched for this long are deleted. */
        val CACHE_MAX_AGE: Duration = Duration.ofHours(24)
    }
}
