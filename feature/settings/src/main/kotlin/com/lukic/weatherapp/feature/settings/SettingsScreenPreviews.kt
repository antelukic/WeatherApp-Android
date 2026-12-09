package com.lukic.weatherapp.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme

@PreviewLightDark
@Composable
private fun SettingsPreview() {
    WeatherTheme {
        SettingsScreen(
            uiState = SettingsPreviewData.uiState,
            onBack = {},
            onSavedCitiesClick = {},
            onLicensesClick = {},
            onAction = {},
        )
    }
}
