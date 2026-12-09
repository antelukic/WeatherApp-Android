package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.model.location.City
import javax.inject.Inject

/** Saves a removed [City] back at its old place, to undo the removal. */
class RestoreSavedCityUseCase @Inject constructor(private val savedCityRepository: SavedCityRepository) {
    suspend operator fun invoke(city: City, index: Int) = savedCityRepository.restoreCity(city, index)
}
