package com.lukic.weatherapp.core.data

import app.cash.turbine.test
import com.lukic.weatherapp.core.data.repository.CityRepositoryImpl
import com.lukic.weatherapp.core.database.dao.RecentCityDao
import com.lukic.weatherapp.core.database.entity.RecentCityEntity
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.network.datasource.CityNetworkDataSource
import com.lukic.weatherapp.core.network.model.NetworkCity
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset
import java.util.Locale
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CityRepositoryImplTest {

    private val network = FakeCityNetworkDataSource()
    private val dao = FakeRecentCityDao()
    private var clock = Clock.fixed(Instant.parse("2026-06-15T12:00:00Z"), ZoneOffset.UTC)
    private val defaultLocale = Locale.getDefault()

    private fun repository() = CityRepositoryImpl(network, dao, clock)

    @Before
    fun setLocale() = Locale.setDefault(Locale.forLanguageTag("hr-HR"))

    @After
    fun restoreLocale() = Locale.setDefault(defaultLocale)

    @Test
    fun `search maps results using the device language`() = runTest {
        val result = repository().searchCities("Vienna")

        assertEquals("Vienna", network.queries.single())
        assertEquals(listOf("Beč", "Vienna"), (result as DataResult.Success).data.map(City::name))
    }

    @Test
    fun `search keeps one result per place`() = runTest {
        val paris =
            NetworkCity(
                name = "Paris",
                latitude = 48.8588897,
                longitude = 2.3200410,
                country = "FR",
                state = "Ile-de-France",
            )
        network.result = DataResult.Success(
            listOf(
                paris,
                // Same ~1 km area as the first result.
                paris.copy(latitude = 48.8534951, longitude = 2.3483915),
                // Same name, state and country, so indistinguishable in the list.
                paris.copy(latitude = 48.8640493, longitude = 2.3310526 + 0.1),
                NetworkCity(
                    name = "Paris",
                    latitude = 33.6617962,
                    longitude = -95.5555130,
                    country = "US",
                    state = "Texas",
                ),
            ),
        )

        val result = repository().searchCities("Paris") as DataResult.Success

        assertEquals(listOf("Ile-de-France", "Texas"), result.data.map(City::state))
    }

    @Test
    fun `search uses the modern language code for city names`() = runTest {
        Locale.setDefault(Locale.forLanguageTag("he-IL"))
        network.result = DataResult.Success(
            listOf(
                NetworkCity(name = "Vienna", localNames = mapOf("he" to "וינה"), latitude = 48.21, longitude = 16.37),
            ),
        )

        val result = repository().searchCities("Vienna") as DataResult.Success

        assertEquals("וינה", result.data.single().name)
    }

    @Test
    fun `search failure is returned as is`() = runTest {
        network.result = DataResult.Failure(NetworkError.NoInternet)

        assertEquals(DataResult.Failure(NetworkError.NoInternet), repository().searchCities("Vienna"))
    }

    @Test
    fun `picked cities are remembered newest first, without duplicates, up to five`() = runTest {
        val cities = List(7) { index -> city(name = "City $index", latitude = index.toDouble()) }

        // A new repository per pick, so each one sees the advanced clock.
        cities.forEach { city ->
            repository().addRecentCity(city)
            clock = Clock.offset(clock, Duration.ofMinutes(1))
        }
        repository().addRecentCity(cities[3])

        repository().recentCities.test {
            assertEquals(listOf("City 3", "City 6", "City 5", "City 4", "City 2"), awaitItem().map(City::name))
        }
    }

    @Test
    fun `a recent city can be removed and all can be cleared`() = runTest {
        val repository = repository()
        val vienna = city(name = "Vienna", latitude = 48.21)
        val split = city(name = "Split", latitude = 43.51)
        repository.addRecentCity(vienna)
        repository.addRecentCity(split)

        repository.removeRecentCity(vienna)
        repository.recentCities.test { assertEquals(listOf(split), awaitItem()) }

        repository.clearRecentCities()
        repository.recentCities.test { assertEquals(emptyList<City>(), awaitItem()) }
    }

    private fun city(name: String, latitude: Double) =
        City(name = name, state = null, countryCode = "HR", coordinates = Coordinates(latitude, 16.0))
}

private class FakeCityNetworkDataSource : CityNetworkDataSource {
    val queries = mutableListOf<String>()
    var result: DataResult<List<NetworkCity>, NetworkError> = DataResult.Success(
        listOf(
            NetworkCity(
                name = "Vienna",
                localNames = mapOf("hr" to "Beč"),
                latitude = 48.21,
                longitude = 16.37,
                country = "AT",
            ),
            NetworkCity(name = "Vienna", latitude = 38.90, longitude = -77.27, country = "US", state = "Virginia"),
        ),
    )

    override suspend fun searchCities(query: String): DataResult<List<NetworkCity>, NetworkError> {
        queries += query
        return result
    }
}

private class FakeRecentCityDao : RecentCityDao {
    private val stored = MutableStateFlow<Map<String, RecentCityEntity>>(emptyMap())

    override fun observe(): Flow<List<RecentCityEntity>> =
        stored.map { cities -> cities.values.sortedByDescending(RecentCityEntity::pickedAtEpochMillis) }

    override suspend fun delete(locationKey: String) = stored.update { it - locationKey }

    override suspend fun deleteAll() = stored.update { emptyMap() }

    override suspend fun upsert(city: RecentCityEntity) = stored.update { it + (city.locationKey to city) }

    override suspend fun deleteAllButNewest(keep: Int) = stored.update { cities ->
        cities.values.sortedByDescending(RecentCityEntity::pickedAtEpochMillis).take(keep).associateBy {
            it.locationKey
        }
    }
}
