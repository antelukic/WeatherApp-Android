package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveCurrentWeatherUseCase @Inject constructor(private val weatherRepository: WeatherRepository) {
    operator fun invoke(coordinates: Coordinates): Flow<CurrentWeather?> =
        weatherRepository.observeCurrentWeather(coordinates)
}
