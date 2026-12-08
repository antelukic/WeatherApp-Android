package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.CityRepository
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import javax.inject.Inject

class SearchCitiesUseCase @Inject constructor(private val cityRepository: CityRepository) {
    suspend operator fun invoke(query: String): DataResult<List<City>, NetworkError> =
        cityRepository.searchCities(query)
}
