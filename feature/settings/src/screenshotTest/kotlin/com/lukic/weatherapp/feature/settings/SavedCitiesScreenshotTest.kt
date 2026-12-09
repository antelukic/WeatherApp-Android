package com.lukic.weatherapp.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.android.tools.screenshot.PreviewTest
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesPreviewData
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesScreen

/** Reference images live in src/screenshotTestDebug/reference; update with `updateDebugScreenshotTest`. */
class SavedCitiesScreenshotTest {

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun SavedCities() {
        WeatherTheme {
            SavedCitiesScreen(uiState = SavedCitiesPreviewData.success, onBack = {}, onAction = {})
        }
    }

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun NoSavedCities() {
        WeatherTheme {
            SavedCitiesScreen(uiState = SavedCitiesPreviewData.empty, onBack = {}, onAction = {})
        }
    }
}
