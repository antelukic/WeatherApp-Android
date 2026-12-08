package com.lukic.weatherapp.feature.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.android.tools.screenshot.PreviewTest
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.ui.weather.WeatherPreviewData
import com.lukic.weatherapp.feature.search.city.CityWeatherScreen
import com.lukic.weatherapp.feature.search.city.CityWeatherUiState

/** Reference images live in src/screenshotTestDebug/reference; update with `updateDebugScreenshotTest`. */
class SearchScreenshotTest {

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun RecentCities() = Search(
        SearchUiState(recentCities = listOf(SearchPreviewData.split, SearchPreviewData.zagreb)),
    )

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun Results() = Search(
        SearchUiState(
            results = SearchResults.Found(listOf(SearchPreviewData.vienna, SearchPreviewData.viennaVirginia)),
        ),
        query = "Vienna",
    )

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun CityWeather() {
        WeatherTheme {
            CityWeatherScreen(
                city = SearchPreviewData.vienna,
                uiState = CityWeatherUiState.Success(
                    weather = WeatherPreviewData.weather.copy(countryCode = "AT"),
                    forecast = WeatherPreviewData.forecast,
                    units = UnitPreferences.Metric,
                    isRefreshing = false,
                    refreshError = null,
                ),
                onBack = {},
                onRefresh = {},
                onRefreshErrorDismiss = {},
            )
        }
    }

    @Composable
    private fun Search(uiState: SearchUiState, query: String = "") {
        WeatherTheme {
            SearchScreen(
                query = query,
                uiState = uiState,
                onQueryChange = {},
                onBack = {},
                onCityClick = {},
                onRecentCityRemove = {},
                onRecentCitiesClear = {},
                onRetry = {},
            )
        }
    }
}
