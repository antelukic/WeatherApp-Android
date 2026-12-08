package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.CityRepository
import com.lukic.weatherapp.core.model.location.City
import javax.inject.Inject

class RemoveRecentCityUseCase @Inject constructor(private val cityRepository: CityRepository) {
    suspend operator fun invoke(city: City) = cityRepository.removeRecentCity(city)
}
