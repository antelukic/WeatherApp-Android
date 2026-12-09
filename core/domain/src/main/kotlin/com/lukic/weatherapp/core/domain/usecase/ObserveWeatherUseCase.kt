package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.weather.LocationWeather
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/** The cached weather of a location, or `null` until its current weather is cached; the forecast is optional. */
class ObserveWeatherUseCase @Inject constructor(private val weatherRepository: WeatherRepository) {
    operator fun invoke(coordinates: Coordinates): Flow<LocationWeather?> = combine(
        weatherRepository.observeCurrentWeather(coordinates),
        weatherRepository.observeForecast(coordinates),
    ) { current, forecast -> current?.let { LocationWeather(current = it, forecast = forecast) } }
}
