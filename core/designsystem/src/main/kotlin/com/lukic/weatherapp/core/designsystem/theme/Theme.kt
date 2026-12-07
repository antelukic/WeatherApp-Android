package com.lukic.weatherapp.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * The app theme: Material 3 Expressive with the brand color schemes (no dynamic color),
 * Roboto Flex typography, the expressive motion scheme and the [WeatherDimensions] tokens.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun WeatherTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalWeatherDimensions provides WeatherDimensions()) {
        MaterialExpressiveTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            motionScheme = MotionScheme.expressive(),
            typography = WeatherTypography,
            content = content,
        )
    }
}

/** Design tokens of [WeatherTheme] that Material 3 doesn't cover, read like `MaterialTheme.colorScheme`. */
object WeatherTheme {
    val dimensions: WeatherDimensions
        @Composable
        @ReadOnlyComposable
        get() = LocalWeatherDimensions.current
}
