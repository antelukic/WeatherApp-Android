package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.EmptyResult
import com.lukic.weatherapp.core.model.result.NetworkError
import javax.inject.Inject

class RefreshCurrentWeatherUseCase @Inject constructor(private val weatherRepository: WeatherRepository) {
    suspend operator fun invoke(coordinates: Coordinates, force: Boolean = false): EmptyResult<NetworkError> =
        weatherRepository.refreshCurrentWeather(coordinates, force)
}
