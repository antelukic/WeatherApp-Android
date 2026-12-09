package com.lukic.weatherapp.core.model.weather

/** Everything known about a location's weather: its current conditions and, when available, its forecast. */
data class LocationWeather(
    val current: CurrentWeather,
    /** `null` while no forecast is cached for the location. */
    val forecast: Forecast?,
)
