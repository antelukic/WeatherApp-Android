package com.lukic.weatherapp.core.data.repository

import com.lukic.weatherapp.core.datastore.SavedCitiesDataSource
import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.domain.repository.SavedCityRepository.Companion.MAX_SAVED_CITIES
import com.lukic.weatherapp.core.model.location.City
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class SavedCityRepositoryImpl @Inject constructor(private val savedCitiesDataSource: SavedCitiesDataSource) :
    SavedCityRepository {

    override val savedCities: Flow<List<City>> = savedCitiesDataSource.savedCities

    override suspend fun toggleCity(city: City) = savedCitiesDataSource.toggle(city, maxCities = MAX_SAVED_CITIES)

    override suspend fun removeCity(city: City) = savedCitiesDataSource.remove(city)

    override suspend fun restoreCity(city: City, index: Int) =
        savedCitiesDataSource.restore(city, index, maxCities = MAX_SAVED_CITIES)

    override suspend fun moveCity(city: City, toIndex: Int) = savedCitiesDataSource.move(city, toIndex)
}
