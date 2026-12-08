package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.CityRepository
import javax.inject.Inject

class ClearRecentCitiesUseCase @Inject constructor(private val cityRepository: CityRepository) {
    suspend operator fun invoke() = cityRepository.clearRecentCities()
}
