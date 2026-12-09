package com.lukic.weatherapp.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.android.tools.screenshot.PreviewTest
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme

/** Reference images live in src/screenshotTestDebug/reference; update with `updateDebugScreenshotTest`. */
class SettingsScreenshotTest {

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun Settings() {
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
}
