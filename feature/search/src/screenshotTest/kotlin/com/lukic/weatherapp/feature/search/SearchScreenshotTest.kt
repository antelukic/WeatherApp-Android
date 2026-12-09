package com.lukic.weatherapp.feature.search

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.android.tools.screenshot.PreviewTest
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme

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
