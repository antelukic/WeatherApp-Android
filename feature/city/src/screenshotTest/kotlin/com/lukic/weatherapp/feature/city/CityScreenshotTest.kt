package com.lukic.weatherapp.feature.city

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.android.tools.screenshot.PreviewTest
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.location.SavedCityStatus
import com.lukic.weatherapp.core.model.result.NetworkError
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

    /** The name is shown while loading, exactly where it stays once the weather is in. */
    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    private fun CityLoading() {
        WeatherTheme {
            CityWeatherScreen(
                city = CityPreviewData.vienna,
                uiState = CityWeatherUiState.Loading,
                saveState = null,
                onBack = {},
                onSaveToggle = {},
                onRefresh = {},
                onRefreshErrorDismiss = {},
            )
        }
    }

    @PreviewTest
    @Preview(showBackground = true)
    @Composable
    private fun CityLoadFailed() {
        WeatherTheme {
            CityWeatherScreen(
                city = CityPreviewData.vienna,
                uiState = CityWeatherUiState.LoadFailed(NetworkError.NoInternet),
                saveState = null,
                onBack = {},
                onSaveToggle = {},
                onRefresh = {},
                onRefreshErrorDismiss = {},
            )
        }
    }
}
