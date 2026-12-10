package com.lukic.weatherapp.core.ui.weather

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.android.tools.screenshot.PreviewTest
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.WeatherCondition

/**
 * The hero card's artwork for every condition, by day and by night (the first frame of its animation). Reference
 * images live in src/screenshotTestDebug/reference; update with `updateDebugScreenshotTest`.
 */
class CurrentConditionsCardScreenshotTest {

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun Card() = WeatherTheme {
        CurrentConditionsCard(WeatherPreviewData.weather, UnitPreferences.Metric)
    }

    @PreviewTest
    @Preview(name = "Day", heightDp = CONDITIONS_HEIGHT)
    @Composable
    private fun EveryConditionByDay() = EveryCondition(isDay = true)

    @PreviewTest
    @Preview(name = "Night", heightDp = CONDITIONS_HEIGHT)
    @Composable
    private fun EveryConditionByNight() = EveryCondition(isDay = false)

    @Composable
    private fun EveryCondition(isDay: Boolean) = WeatherTheme {
        Column(
            modifier = Modifier.padding(WeatherTheme.dimensions.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(WeatherTheme.dimensions.spacing.medium),
        ) {
            WeatherCondition.entries.forEach { condition ->
                CurrentConditionsCard(
                    weather = WeatherPreviewData.weather.copy(condition = condition, isDay = isDay),
                    units = UnitPreferences.Metric,
                )
            }
        }
    }

    private companion object {
        /** Room for all 13 cards. */
        const val CONDITIONS_HEIGHT = 2_600
    }
}
