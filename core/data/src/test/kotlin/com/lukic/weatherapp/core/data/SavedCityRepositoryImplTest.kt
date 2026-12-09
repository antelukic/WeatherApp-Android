package com.lukic.weatherapp.core.data

import com.lukic.weatherapp.core.data.repository.SavedCityRepositoryImpl
import com.lukic.weatherapp.core.datastore.SavedCitiesDataSource
import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SavedCityRepositoryImplTest {

    private val dataSource = RecordingSavedCitiesDataSource()
    private val repository = SavedCityRepositoryImpl(dataSource)
    private val vienna =
        City(name = "Vienna", state = null, countryCode = "AT", coordinates = Coordinates(48.21, 16.37))

    @Test
    fun `toggle passes the city and the saved city limit to the data source`() = runTest {
        repository.toggleCity(vienna)

        assertEquals(listOf(vienna to SavedCityRepository.MAX_SAVED_CITIES), dataSource.toggles)
    }

    @Test
    fun `restore passes the place and the saved city limit to the data source`() = runTest {
        repository.restoreCity(vienna, index = 2)

        assertEquals(listOf(Triple(vienna, 2, SavedCityRepository.MAX_SAVED_CITIES)), dataSource.restores)
    }
}

/** Records calls; the storage behaviour is tested in :core:datastore. */
private class RecordingSavedCitiesDataSource : SavedCitiesDataSource {
    val toggles = mutableListOf<Pair<City, Int>>()
    val restores = mutableListOf<Triple<City, Int, Int>>()
    override val savedCities: Flow<List<City>> = flowOf(emptyList())

    override suspend fun toggle(city: City, maxCities: Int) {
        toggles += city to maxCities
    }

    override suspend fun remove(city: City) = Unit

    override suspend fun restore(city: City, index: Int, maxCities: Int) {
        restores += Triple(city, index, maxCities)
    }

    override suspend fun move(city: City, toIndex: Int) = Unit
}
