package com.lukic.weatherapp.feature.city

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.android.tools.screenshot.PreviewTest
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.location.SavedCityStatus
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.ui.weather.WeatherPreviewData

/** Reference images live in src/screenshotTestDebug/reference; update with `updateDebugScreenshotTest`. */
class CityScreenshotTest {

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun CityWeather() {
        WeatherTheme {
            CityWeatherScreen(
                city = CityPreviewData.vienna,
                uiState = CityWeatherUiState.Success(
                    weather = WeatherPreviewData.weather.copy(countryCode = "AT"),
                    forecast = WeatherPreviewData.forecast,
                    units = UnitPreferences.Metric,
                    isRefreshing = false,
                    refreshError = null,
                ),
                saveState = SavedCityStatus(),
                onBack = {},
                onSaveToggle = {},
                onRefresh = {},
                onRefreshErrorDismiss = {},
            )
        }
    }
}
