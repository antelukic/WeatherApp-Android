package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.LocationRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.LocationError
import javax.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(private val locationRepository: LocationRepository) {
    suspend operator fun invoke(): DataResult<Coordinates, LocationError> = locationRepository.getCurrentLocation()
}
