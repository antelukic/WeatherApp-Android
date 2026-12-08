package com.lukic.weatherapp.feature.home

import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.ui.weather.WeatherPreviewData

/** Deterministic home screen states for previews, screenshot tests and UI tests. */
internal object HomePreviewData {
    val success = HomeUiState.Success(
        weather = WeatherPreviewData.weather,
        forecast = WeatherPreviewData.forecast,
        units = UnitPreferences.Metric,
        isRefreshing = false,
        message = null,
    )
}
