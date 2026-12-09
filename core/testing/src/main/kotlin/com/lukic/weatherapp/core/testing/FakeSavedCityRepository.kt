package com.lukic.weatherapp.core.testing

import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.domain.repository.SavedCityRepository.Companion.MAX_SAVED_CITIES
import com.lukic.weatherapp.core.model.location.City
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * Saved cities kept in memory with the real limit; tests may also set [savedCities] directly. Matching nearby
 * coordinates as the same place is stored behaviour, tested in :core:datastore.
 */
class FakeSavedCityRepository : SavedCityRepository {
    override val savedCities = MutableStateFlow<List<City>>(emptyList())

    override suspend fun toggleCity(city: City) = savedCities.update { cities ->
        when {
            city in cities -> cities - city
            cities.size < MAX_SAVED_CITIES -> cities + city
            else -> cities
        }
    }

    override suspend fun removeCity(city: City) = savedCities.update { it - city }

    override suspend fun restoreCity(city: City, index: Int) = savedCities.update { cities ->
        if (city in cities || cities.size >= MAX_SAVED_CITIES) {
            cities
        } else {
            cities.toMutableList().apply { add(index.coerceIn(0, size), city) }
        }
    }

    override suspend fun moveCity(city: City, toIndex: Int) = savedCities.update { cities ->
        if (city !in cities) {
            cities
        } else {
            cities.toMutableList().apply {
                remove(city)
                add(toIndex.coerceIn(0, size), city)
            }
        }
    }
}
