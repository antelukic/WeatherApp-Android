package com.lukic.weatherapp.core.data

import app.cash.turbine.test
import com.lukic.weatherapp.core.data.repository.OfflineFirstWeatherRepository
import com.lukic.weatherapp.core.database.dao.CurrentWeatherDao
import com.lukic.weatherapp.core.database.entity.CurrentWeatherEntity
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.network.datasource.WeatherNetworkDataSource
import com.lukic.weatherapp.core.network.model.NetworkCurrentWeather
import com.lukic.weatherapp.core.network.model.NetworkUvIndex
import com.lukic.weatherapp.core.network.model.NetworkUvReading
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OfflineFirstWeatherRepositoryTest {

    private val now = Instant.parse("2026-06-15T12:00:00Z")
    private val coordinates = Coordinates(latitude = 43.51, longitude = 16.44)
    private val network = FakeWeatherNetworkDataSource()
    private val dao = FakeCurrentWeatherDao()
    private var clock = Clock.fixed(now, ZoneOffset.UTC)

    private fun repository() = OfflineFirstWeatherRepository(network, dao, clock)

    @Test
    fun `refresh stores fetched weather and emits it`() = runTest {
        val repository = repository()

        repository.observeCurrentWeather(coordinates).test {
            assertNull(awaitItem())

            val result = repository.refreshCurrentWeather(coordinates, force = false)

            assertEquals(DataResult.Success(Unit), result)
            val weather = awaitItem()!!
            assertEquals("Split", weather.locationName)
            assertEquals(5.4, weather.uvIndex?.value)
            assertEquals(now, weather.fetchedAt)
        }
    }

    @Test
    fun `fresh cache skips the network unless forced`() = runTest {
        repository().refreshCurrentWeather(coordinates, force = false)
        clock = Clock.offset(clock, Duration.ofMinutes(5))

        repository().refreshCurrentWeather(coordinates, force = false)
        assertEquals(1, network.weatherRequests)

        repository().refreshCurrentWeather(coordinates, force = true)
        assertEquals(2, network.weatherRequests)
    }

    @Test
    fun `stale cache is refreshed`() = runTest {
        repository().refreshCurrentWeather(coordinates, force = false)
        clock = Clock.offset(clock, Duration.ofMinutes(11))

        repository().refreshCurrentWeather(coordinates, force = false)

        assertEquals(2, network.weatherRequests)
    }

    @Test
    fun `refresh drops locations not fetched within the last day`() = runTest {
        val elsewhere = Coordinates(latitude = 45.81, longitude = 15.98)
        repository().refreshCurrentWeather(elsewhere, force = false)
        clock = Clock.offset(clock, Duration.ofHours(23))
        repository().refreshCurrentWeather(coordinates, force = false)
        assertEquals(setOf(elsewhere.cacheKey, coordinates.cacheKey), dao.stored.value.keys)

        clock = Clock.offset(clock, Duration.ofHours(2))
        repository().refreshCurrentWeather(coordinates, force = false)

        assertEquals(setOf(coordinates.cacheKey), dao.stored.value.keys)
    }

    @Test
    fun `uv failure is not fatal`() = runTest {
        network.uvResult = DataResult.Failure(NetworkError.Timeout)

        val result = repository().refreshCurrentWeather(coordinates, force = false)

        assertEquals(DataResult.Success(Unit), result)
        assertNull(dao.stored.value.values.single().uvIndex)
    }

    @Test
    fun `weather failure is returned and keeps the cache untouched`() = runTest {
        network.weatherResult = DataResult.Failure(NetworkError.NoInternet)

        val result = repository().refreshCurrentWeather(coordinates, force = true)

        assertEquals(DataResult.Failure(NetworkError.NoInternet), result)
        assertEquals(emptyMap<String, CurrentWeatherEntity>(), dao.stored.value)
    }
}

private class FakeWeatherNetworkDataSource : WeatherNetworkDataSource {
    var weatherResult: DataResult<NetworkCurrentWeather, NetworkError> = DataResult.Success(networkCurrentWeather())
    var uvResult: DataResult<NetworkUvIndex, NetworkError> = DataResult.Success(NetworkUvIndex(NetworkUvReading(5.4)))
    var weatherRequests = 0

    override suspend fun getCurrentWeather(coordinates: Coordinates): DataResult<NetworkCurrentWeather, NetworkError> {
        weatherRequests++
        return weatherResult
    }

    override suspend fun getUvIndex(coordinates: Coordinates): DataResult<NetworkUvIndex, NetworkError> = uvResult
}

private class FakeCurrentWeatherDao : CurrentWeatherDao {
    val stored = MutableStateFlow<Map<String, CurrentWeatherEntity>>(emptyMap())

    override fun observe(locationKey: String): Flow<CurrentWeatherEntity?> = stored.map { it[locationKey] }

    override suspend fun getFetchedAt(locationKey: String): Long? = stored.value[locationKey]?.fetchedAtEpochMillis

    override suspend fun upsert(entity: CurrentWeatherEntity) {
        stored.update { it + (entity.locationKey to entity) }
    }

    override suspend fun deleteFetchedBefore(epochMillis: Long) {
        stored.update { entries -> entries.filterValues { it.fetchedAtEpochMillis >= epochMillis } }
    }
}
