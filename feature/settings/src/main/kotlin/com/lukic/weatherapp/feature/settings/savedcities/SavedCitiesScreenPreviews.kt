package com.lukic.weatherapp.feature.settings.savedcities

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme

@PreviewLightDark
@Composable
private fun SavedCitiesPreview() {
    WeatherTheme {
        SavedCitiesScreen(uiState = SavedCitiesPreviewData.success, onBack = {}, onAction = {})
    }
}

@PreviewLightDark
@Composable
private fun NoSavedCitiesPreview() {
    WeatherTheme {
        SavedCitiesScreen(uiState = SavedCitiesPreviewData.empty, onBack = {}, onAction = {})
    }
}
