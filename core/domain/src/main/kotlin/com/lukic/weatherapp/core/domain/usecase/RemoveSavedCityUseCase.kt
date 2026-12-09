package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.model.location.City
import javax.inject.Inject

/** Removes a saved [City]. */
class RemoveSavedCityUseCase @Inject constructor(private val savedCityRepository: SavedCityRepository) {
    suspend operator fun invoke(city: City) = savedCityRepository.removeCity(city)
}
