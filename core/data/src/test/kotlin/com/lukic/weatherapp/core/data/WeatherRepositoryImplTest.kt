package com.lukic.weatherapp.core.data

import app.cash.turbine.test
import com.lukic.weatherapp.core.data.repository.WeatherRepositoryImpl
import com.lukic.weatherapp.core.database.dao.CurrentWeatherDao
import com.lukic.weatherapp.core.database.dao.ForecastDao
import com.lukic.weatherapp.core.database.entity.CurrentWeatherEntity
import com.lukic.weatherapp.core.database.entity.ForecastEntryEntity
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.network.datasource.WeatherNetworkDataSource
import com.lukic.weatherapp.core.network.model.NetworkCity
import com.lukic.weatherapp.core.network.model.NetworkCurrentWeather
import com.lukic.weatherapp.core.network.model.NetworkForecast
import com.lukic.weatherapp.core.network.model.NetworkUvIndex
import com.lukic.weatherapp.core.network.model.NetworkUvReading
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class WeatherRepositoryImplTest {

    private val now = Instant.parse("2026-06-15T12:00:00Z")
    private val coordinates = Coordinates(latitude = 43.51, longitude = 16.44)
    private val network = FakeWeatherNetworkDataSource()
    private val currentWeatherDao = FakeCurrentWeatherDao()
    private val forecastDao = FakeForecastDao()
    private var clock = Clock.fixed(now, ZoneOffset.UTC)

    private val zagreb = NetworkCity(
        name = "City of Zagreb",
        localNames = mapOf("hr" to "Grad Zagreb"),
        latitude = 45.81,
        longitude = 15.98,
        country = "HR",
    )

    private fun repository() = WeatherRepositoryImpl(network, currentWeatherDao, forecastDao, clock)

    @Test
    fun `refresh stores fetched weather and emits it`() = runTest {
        val repository = repository()

        repository.observeCurrentWeather(coordinates).test {
            assertNull(awaitItem())

            val result = repository.refreshWeather(coordinates, force = false)

            assertEquals(DataResult.Success(Unit), result)
            val weather = awaitItem()!!
            assertEquals("Split", weather.locationName)
            assertEquals(5.4, weather.uvIndex?.value)
            assertEquals(now, weather.fetchedAt)
        }
    }

    @Test
    fun `the place is named from reverse geocoding, in the phone's language when the provider has it`() = runTest {
        network.placeResult = DataResult.Success(listOf(zagreb))
        val repository = repository()

        withDefaultLocale(Locale.ENGLISH) { repository.refreshWeather(coordinates, force = true) }
        assertEquals("City of Zagreb", repository.observeCurrentWeather(coordinates).first()?.locationName)

        withDefaultLocale(Locale.forLanguageTag("hr-HR")) { repository.refreshWeather(coordinates, force = true) }
        assertEquals("Grad Zagreb", repository.observeCurrentWeather(coordinates).first()?.locationName)
    }

    @Test
    fun `without a place from reverse geocoding, the weather response's name is kept`() = runTest {
        network.placeResult = DataResult.Failure(NetworkError.Timeout)

        repository().refreshWeather(coordinates, force = true)

        assertEquals("Split", repository().observeCurrentWeather(coordinates).first()?.locationName)
    }

    @Test
    fun `a fresh cache is downloaded again when the app's language changed`() = runTest {
        network.placeResult = DataResult.Success(listOf(zagreb))
        val repository = repository()
        withDefaultLocale(Locale.ENGLISH) { repository.refreshWeather(coordinates, force = false) }
        clock = Clock.offset(clock, Duration.ofMinutes(5))

        withDefaultLocale(Locale.ENGLISH) { repository.refreshWeather(coordinates, force = false) }
        assertEquals(1, network.weatherRequests)

        withDefaultLocale(Locale.forLanguageTag("hr-HR")) { repository.refreshWeather(coordinates, force = false) }
        assertEquals(2, network.weatherRequests)
        assertEquals("Grad Zagreb", repository.observeCurrentWeather(coordinates).first()?.locationName)
    }

    private suspend fun withDefaultLocale(locale: Locale, block: suspend () -> Unit) {
        val previous = Locale.getDefault()
        Locale.setDefault(locale)
        try {
            block()
        } finally {
            Locale.setDefault(previous)
        }
    }

    @Test
    fun `refresh stores the forecast and emits its upcoming hours and full days`() = runTest {
        val repository = repository()

        repository.observeForecast(coordinates).test {
            assertNull(awaitItem())

            repository.refreshWeather(coordinates, force = false)

            val forecast = awaitItem()!!
            assertEquals(ZoneOffset.ofHours(2), forecast.utcOffset)
            assertEquals(8, forecast.hourly.size)
            assertEquals(4, forecast.daily.size)
            assertEquals(40, forecastDao.stored.value.getValue(coordinates.cacheKey).size)
        }
    }

    @Test
    fun `fresh cache skips the network unless forced`() = runTest {
        repository().refreshWeather(coordinates, force = false)
        clock = Clock.offset(clock, Duration.ofMinutes(5))

        repository().refreshWeather(coordinates, force = false)
        assertEquals(1, network.weatherRequests)
        assertEquals(1, network.forecastRequests)

        repository().refreshWeather(coordinates, force = true)
        assertEquals(2, network.weatherRequests)
        assertEquals(2, network.forecastRequests)
    }

    @Test
    fun `refreshes started together download once`() = runTest {
        network.delayMillis = 1_000
        val repository = repository()

        val first = async { repository.refreshWeather(coordinates, force = false) }
        val second = async { repository.refreshWeather(coordinates, force = false) }

        assertEquals(DataResult.Success(Unit), first.await())
        assertEquals(DataResult.Success(Unit), second.await())
        assertEquals(1, network.weatherRequests)
        assertEquals(1, network.forecastRequests)
    }

    @Test
    fun `stale cache is refreshed`() = runTest {
        repository().refreshWeather(coordinates, force = false)
        clock = Clock.offset(clock, Duration.ofMinutes(11))

        repository().refreshWeather(coordinates, force = false)

        assertEquals(2, network.weatherRequests)
    }

    @Test
    fun `missing forecast makes fresh current weather count as stale`() = runTest {
        network.forecastResult = DataResult.Failure(NetworkError.Timeout)
        repository().refreshWeather(coordinates, force = false)
        network.forecastResult = DataResult.Success(networkForecast())

        repository().refreshWeather(coordinates, force = false)

        assertEquals(2, network.forecastRequests)
        assertNotNull(forecastDao.stored.value[coordinates.cacheKey])
    }

    @Test
    fun `refresh drops locations not fetched within the last day`() = runTest {
        val elsewhere = Coordinates(latitude = 45.81, longitude = 15.98)
        repository().refreshWeather(elsewhere, force = false)
        clock = Clock.offset(clock, Duration.ofHours(23))
        repository().refreshWeather(coordinates, force = false)
        assertEquals(setOf(elsewhere.cacheKey, coordinates.cacheKey), currentWeatherDao.stored.value.keys)
        assertEquals(setOf(elsewhere.cacheKey, coordinates.cacheKey), forecastDao.stored.value.keys)

        clock = Clock.offset(clock, Duration.ofHours(2))
        repository().refreshWeather(coordinates, force = false)

        assertEquals(setOf(coordinates.cacheKey), currentWeatherDao.stored.value.keys)
        assertEquals(setOf(coordinates.cacheKey), forecastDao.stored.value.keys)
    }

    @Test
    fun `uv failure is not fatal`() = runTest {
        network.uvResult = DataResult.Failure(NetworkError.Timeout)

        val result = repository().refreshWeather(coordinates, force = false)

        assertEquals(DataResult.Success(Unit), result)
        assertNull(currentWeatherDao.stored.value.values.single().uvIndex)
    }

    @Test
    fun `forecast failure keeps new current weather and the old forecast and is reported`() = runTest {
        repository().refreshWeather(coordinates, force = false)
        val cachedForecast = forecastDao.stored.value
        clock = Clock.offset(clock, Duration.ofMinutes(30))
        network.forecastResult = DataResult.Failure(NetworkError.Server(503))

        val result = repository().refreshWeather(coordinates, force = false)

        assertEquals(DataResult.Failure(NetworkError.Server(503)), result)
        assertEquals(clock.millis(), currentWeatherDao.stored.value.getValue(coordinates.cacheKey).fetchedAtEpochMillis)
        assertEquals(cachedForecast, forecastDao.stored.value)
    }

    @Test
    fun `weather failure is returned and keeps the cache untouched`() = runTest {
        network.weatherResult = DataResult.Failure(NetworkError.NoInternet)

        val result = repository().refreshWeather(coordinates, force = true)

        assertEquals(DataResult.Failure(NetworkError.NoInternet), result)
        assertEquals(emptyMap<String, CurrentWeatherEntity>(), currentWeatherDao.stored.value)
        assertEquals(emptyMap<String, List<ForecastEntryEntity>>(), forecastDao.stored.value)
    }
}

private class FakeWeatherNetworkDataSource : WeatherNetworkDataSource {
    var weatherResult: DataResult<NetworkCurrentWeather, NetworkError> = DataResult.Success(networkCurrentWeather())
    var forecastResult: DataResult<NetworkForecast, NetworkError> = DataResult.Success(networkForecast())
    var uvResult: DataResult<NetworkUvIndex, NetworkError> = DataResult.Success(
        NetworkUvIndex(NetworkUvReading(uvi = 5.4)),
    )

    /** No place by default, so the weather response's name is used. */
    var placeResult: DataResult<List<NetworkCity>, NetworkError> = DataResult.Success(emptyList())
    var weatherRequests = 0
    var forecastRequests = 0

    /** How long each download takes, in virtual time. */
    var delayMillis = 0L

    override suspend fun getCurrentWeather(coordinates: Coordinates): DataResult<NetworkCurrentWeather, NetworkError> {
        weatherRequests++
        delay(delayMillis)
        return weatherResult
    }

    override suspend fun getForecast(coordinates: Coordinates): DataResult<NetworkForecast, NetworkError> {
        forecastRequests++
        return forecastResult
    }

    override suspend fun getUvIndex(coordinates: Coordinates): DataResult<NetworkUvIndex, NetworkError> = uvResult

    override suspend fun getPlace(coordinates: Coordinates): DataResult<List<NetworkCity>, NetworkError> = placeResult
}

private class FakeCurrentWeatherDao : CurrentWeatherDao {
    val stored = MutableStateFlow<Map<String, CurrentWeatherEntity>>(emptyMap())

    override fun observe(locationKey: String): Flow<CurrentWeatherEntity?> = stored.map { it[locationKey] }

    override suspend fun getFetchedAt(locationKey: String): Long? = stored.value[locationKey]?.fetchedAtEpochMillis

    override suspend fun getLanguage(locationKey: String): String? = stored.value[locationKey]?.language

    override suspend fun upsert(entity: CurrentWeatherEntity) {
        stored.update { it + (entity.locationKey to entity) }
    }

    override suspend fun deleteFetchedBefore(epochMillis: Long) {
        stored.update { entries -> entries.filterValues { it.fetchedAtEpochMillis >= epochMillis } }
    }
}

private class FakeForecastDao : ForecastDao {
    val stored = MutableStateFlow<Map<String, List<ForecastEntryEntity>>>(emptyMap())

    override fun observe(locationKey: String): Flow<List<ForecastEntryEntity>> =
        stored.map { it[locationKey].orEmpty() }

    override suspend fun getFetchedAt(locationKey: String): Long? =
        stored.value[locationKey]?.minOfOrNull(ForecastEntryEntity::fetchedAtEpochMillis)

    override suspend fun replace(locationKey: String, entries: List<ForecastEntryEntity>) {
        stored.update { it + (locationKey to entries) }
    }

    override suspend fun deleteFetchedBefore(epochMillis: Long) {
        stored.update { all -> all.filterValues { entries -> entries.all { it.fetchedAtEpochMillis >= epochMillis } } }
    }

    override suspend fun deleteLocation(locationKey: String) {
        stored.update { it - locationKey }
    }

    override suspend fun insert(entries: List<ForecastEntryEntity>) {
        stored.update { all ->
            all + entries.groupBy(ForecastEntryEntity::locationKey).mapValues { (key, new) -> all[key].orEmpty() + new }
        }
    }
}
