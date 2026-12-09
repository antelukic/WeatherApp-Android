package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.model.location.City
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveSavedCitiesUseCase @Inject constructor(private val savedCityRepository: SavedCityRepository) {
    operator fun invoke(): Flow<List<City>> = savedCityRepository.savedCities
}
