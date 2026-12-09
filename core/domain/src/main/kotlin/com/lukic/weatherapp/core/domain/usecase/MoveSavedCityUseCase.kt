package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.model.location.City
import javax.inject.Inject

/** Moves a saved [City] to another place in the list, which is also the order of home's pages. */
class MoveSavedCityUseCase @Inject constructor(private val savedCityRepository: SavedCityRepository) {
    suspend operator fun invoke(city: City, toIndex: Int) = savedCityRepository.moveCity(city, toIndex)
}
