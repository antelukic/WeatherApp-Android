package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.CityRepository
import com.lukic.weatherapp.core.model.location.City
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveRecentCitiesUseCase @Inject constructor(private val cityRepository: CityRepository) {
    operator fun invoke(): Flow<List<City>> = cityRepository.recentCities
}
