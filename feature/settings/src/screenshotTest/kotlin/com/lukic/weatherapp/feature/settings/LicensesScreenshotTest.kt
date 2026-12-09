package com.lukic.weatherapp.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.android.tools.screenshot.PreviewTest
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.feature.settings.licenses.LicensesPreviewData
import com.lukic.weatherapp.feature.settings.licenses.LicensesScreen

/** Reference images live in src/screenshotTestDebug/reference; update with `updateDebugScreenshotTest`. */
class LicensesScreenshotTest {

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun Licenses() {
        WeatherTheme {
            LicensesScreen(uiState = LicensesPreviewData.success, onBack = {})
        }
    }
}
