package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.model.location.City
import javax.inject.Inject

/** Saves [City], or removes it when it is already saved. */
class ToggleSavedCityUseCase @Inject constructor(private val savedCityRepository: SavedCityRepository) {
    /** @return whether the city is saved afterwards. */
    suspend operator fun invoke(city: City): Boolean = savedCityRepository.toggleCity(city)
}
