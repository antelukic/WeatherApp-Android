package com.lukic.weatherapp.feature.settings.licenses

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme

@PreviewLightDark
@Composable
private fun LicensesPreview() {
    WeatherTheme {
        LicensesScreen(uiState = LicensesPreviewData.success, onBack = {})
    }
}
