package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SavedCitiesDataSourceImplTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val vienna = city("Vienna", 48.21, 16.37)
    private val split = city("Split", 43.51, 16.44)
    private val zagreb = city("Zagreb", 45.81, 15.98)

    private fun TestScope.dataSource(file: File = folder.newFile("saved_cities.json").also { it.delete() }) =
        SavedCitiesDataSourceImpl(
            DataStoreFactory.create(
                serializer = SavedCitiesSerializer,
                corruptionHandler = ReplaceFileCorruptionHandler { SavedCitiesSerializer.defaultValue },
                scope = backgroundScope,
                produceFile = { file },
            ),
        )

    @Test
    fun `saved cities are kept oldest first`() = runTest {
        val dataSource = dataSource()

        dataSource.toggle(vienna, maxCities = 10)
        dataSource.toggle(split, maxCities = 10)

        assertEquals(listOf(vienna, split), dataSource.savedCities.first())
    }

    @Test
    fun `toggling a saved place removes it, also when its coordinates differ slightly`() = runTest {
        val dataSource = dataSource()
        dataSource.toggle(vienna, maxCities = 10)
        dataSource.toggle(split, maxCities = 10)

        dataSource.toggle(vienna.copy(coordinates = Coordinates(48.2101, 16.3702)), maxCities = 10)

        assertEquals(listOf(split), dataSource.savedCities.first())
    }

    @Test
    fun `nothing is saved beyond the limit`() = runTest {
        val dataSource = dataSource()
        dataSource.toggle(vienna, maxCities = 1)

        dataSource.toggle(split, maxCities = 1)

        assertEquals(listOf(vienna), dataSource.savedCities.first())
    }

    @Test
    fun `a saved city can be removed at the limit`() = runTest {
        val dataSource = dataSource()
        dataSource.toggle(vienna, maxCities = 1)

        dataSource.toggle(vienna, maxCities = 1)

        assertEquals(emptyList<City>(), dataSource.savedCities.first())
    }

    @Test
    fun `concurrent toggles are applied one after another`() = runTest {
        val dataSource = dataSource()

        List(2) { async { dataSource.toggle(vienna, maxCities = 10) } }.awaitAll()

        assertEquals(emptyList<City>(), dataSource.savedCities.first())
    }

    @Test
    fun `remove takes out only that place, also when its coordinates differ slightly`() = runTest {
        val dataSource = dataSource(vienna, split)

        dataSource.remove(vienna.copy(coordinates = Coordinates(48.2101, 16.3702)))
        dataSource.remove(zagreb)

        assertEquals(listOf(split), dataSource.savedCities.first())
    }

    @Test
    fun `restore puts a removed city back at its old place`() = runTest {
        val dataSource = dataSource(vienna, split, zagreb)
        dataSource.remove(split)

        dataSource.restore(split, index = 1, maxCities = 10)

        assertEquals(listOf(vienna, split, zagreb), dataSource.savedCities.first())
    }

    @Test
    fun `restore past the end adds the city last`() = runTest {
        val dataSource = dataSource(vienna)

        dataSource.restore(split, index = 5, maxCities = 10)

        assertEquals(listOf(vienna, split), dataSource.savedCities.first())
    }

    @Test
    fun `restore keeps a saved city once and respects the limit`() = runTest {
        val dataSource = dataSource(vienna)

        dataSource.restore(vienna, index = 0, maxCities = 10)
        dataSource.restore(split, index = 0, maxCities = 1)

        assertEquals(listOf(vienna), dataSource.savedCities.first())
    }

    @Test
    fun `move puts the city at the new place and keeps the others in order`() = runTest {
        val dataSource = dataSource(vienna, split, zagreb)

        dataSource.move(vienna, toIndex = 2)
        assertEquals(listOf(split, zagreb, vienna), dataSource.savedCities.first())

        dataSource.move(vienna, toIndex = 0)
        assertEquals(listOf(vienna, split, zagreb), dataSource.savedCities.first())

        dataSource.move(split, toIndex = 99)
        assertEquals(listOf(vienna, zagreb, split), dataSource.savedCities.first())
    }

    @Test
    fun `moving a city that isn't saved changes nothing`() = runTest {
        val dataSource = dataSource(vienna, split)

        dataSource.move(zagreb, toIndex = 0)

        assertEquals(listOf(vienna, split), dataSource.savedCities.first())
    }

    @Test
    fun `a corrupt file is replaced with an empty list`() = runTest {
        val file = folder.newFile("corrupt.json").apply { writeText("{ not json") }

        assertEquals(emptyList<City>(), dataSource(file).savedCities.first())
    }

    @Test
    fun `failing storage reads as no saved cities and ignores changes`() = runTest {
        val dataSource = SavedCitiesDataSourceImpl(FailingDataStore())

        dataSource.toggle(vienna, maxCities = 10)

        assertEquals(emptyList<City>(), dataSource.savedCities.first())
    }

    @Test
    fun `stored cities read back unchanged`() = runTest {
        val stored = SavedCitiesData(listOf(vienna.asData(), split.copy(state = "Dalmatia").asData()))
        val bytes = ByteArrayOutputStream().also { SavedCitiesSerializer.writeTo(stored, it) }.toByteArray()

        assertEquals(stored, SavedCitiesSerializer.readFrom(ByteArrayInputStream(bytes)))
    }

    private suspend fun TestScope.dataSource(vararg saved: City) =
        dataSource().apply { saved.forEach { toggle(it, maxCities = 10) } }

    private fun city(name: String, latitude: Double, longitude: Double) =
        City(name = name, state = null, countryCode = "AT", coordinates = Coordinates(latitude, longitude))
}
