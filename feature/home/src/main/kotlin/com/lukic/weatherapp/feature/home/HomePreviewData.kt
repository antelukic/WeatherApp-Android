package com.lukic.weatherapp.feature.home

import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.ui.weather.WeatherPreviewData

/** Deterministic home screen states for previews, screenshot tests and UI tests. */
internal object HomePreviewData {
    val savedCities = listOf(
        City(name = "Vienna", state = null, countryCode = "AT", coordinates = Coordinates(48.21, 16.37)),
        City(name = "Zagreb", state = null, countryCode = "HR", coordinates = Coordinates(45.81, 15.98)),
    )

    val success = HomeUiState.Success(
        weather = WeatherPreviewData.weather,
        forecast = WeatherPreviewData.forecast,
        units = UnitPreferences.Metric,
        isRefreshing = false,
        message = null,
    )
}
