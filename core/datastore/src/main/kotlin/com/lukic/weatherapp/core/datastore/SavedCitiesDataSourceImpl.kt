package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.DataStore
import com.lukic.weatherapp.core.model.location.City
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class SavedCitiesDataSourceImpl @Inject constructor(private val dataStore: DataStore<SavedCitiesData>) :
    SavedCitiesDataSource {

    override val savedCities: Flow<List<City>> = dataStore.dataOrDefault(SavedCitiesData()).map { data ->
        data.cities.map { it.asExternalModel() }
    }

    // Read and write in one atomic update: quick repeated taps toggle in turn and can't exceed the limit.
    override suspend fun toggle(city: City, maxCities: Int) {
        dataStore.updateDataOrKeep { data ->
            when {
                data.cities.any { it.isSamePlaceAs(city) } -> data.without(city)
                data.cities.size >= maxCities -> data
                else -> data.copy(cities = data.cities + city.asData())
            }
        }
    }

    override suspend fun remove(city: City) {
        dataStore.updateDataOrKeep { data -> data.without(city) }
    }

    override suspend fun restore(city: City, index: Int, maxCities: Int) {
        dataStore.updateDataOrKeep { data ->
            if (data.cities.any { it.isSamePlaceAs(city) } || data.cities.size >= maxCities) {
                data
            } else {
                data.copy(cities = data.cities.toMutableList().apply { add(index.coerceIn(0, size), city.asData()) })
            }
        }
    }

    override suspend fun move(city: City, toIndex: Int) {
        dataStore.updateDataOrKeep { data ->
            val from = data.cities.indexOfFirst { it.isSamePlaceAs(city) }
            if (from == -1) {
                data
            } else {
                val cities = data.cities.toMutableList()
                val moved = cities.removeAt(from)
                cities.add(toIndex.coerceIn(0, cities.size), moved)
                data.copy(cities = cities)
            }
        }
    }

    private fun SavedCitiesData.without(city: City) = copy(cities = cities.filterNot { it.isSamePlaceAs(city) })

    /** Places within the same ~1 km area are the same saved city (see `Coordinates.cacheKey`). */
    private fun SavedCityData.isSamePlaceAs(city: City) =
        asExternalModel().coordinates.cacheKey == city.coordinates.cacheKey
}
