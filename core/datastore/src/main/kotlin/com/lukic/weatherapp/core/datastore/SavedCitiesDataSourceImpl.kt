package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.DataStore
import com.lukic.weatherapp.core.model.location.City
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class SavedCitiesDataSourceImpl @Inject constructor(private val dataStore: DataStore<SavedCitiesData>) :
    SavedCitiesDataSource {

    override val savedCities: Flow<List<City>> = dataStore.data.map { data -> data.cities.map { it.asExternalModel() } }

    // Read and write in one atomic update: quick repeated taps toggle in turn and can't exceed the limit.
    override suspend fun toggle(city: City, maxCities: Int): Boolean {
        val updated = dataStore.updateData { data ->
            when {
                data.cities.any { it.isSamePlaceAs(city) } ->
                    data.copy(cities = data.cities.filterNot { it.isSamePlaceAs(city) })

                data.cities.size >= maxCities -> data

                else -> data.copy(cities = data.cities + city.asData())
            }
        }
        return updated.cities.any { it.isSamePlaceAs(city) }
    }

    /** Places within the same ~1 km area are the same saved city (see `Coordinates.cacheKey`). */
    private fun SavedCityData.isSamePlaceAs(city: City) =
        asExternalModel().coordinates.cacheKey == city.coordinates.cacheKey
}
