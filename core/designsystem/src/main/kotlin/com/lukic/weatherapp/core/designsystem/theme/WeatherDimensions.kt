package com.lukic.weatherapp.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Dimension tokens of the design system. Read them through [WeatherTheme.dimensions] instead of
 * hard-coding dp values, so spacing and sizes stay consistent and can be changed in one place.
 */
@Immutable
data class WeatherDimensions(
    val spacing: Spacing = Spacing(),
    val iconSize: IconSize = IconSize(),
    /** Expressive shape behind the icon of a full-screen message state. */
    val messageBadgeSize: Dp = 120.dp,
    /** Expressive shape behind the condition icon of the current conditions card. */
    val conditionBadgeSize: Dp = 112.dp,
    /** Widest a full-screen message may get, to keep lines readable on large screens. */
    val maxMessageWidth: Dp = 480.dp,
    /** Widest the main content may get on large screens. */
    val maxContentWidth: Dp = 840.dp,
) {
    @Immutable
    data class Spacing(
        val extraSmall: Dp = 4.dp,
        val small: Dp = 8.dp,
        val medium: Dp = 12.dp,
        val large: Dp = 16.dp,
        val extraLarge: Dp = 24.dp,
    )

    @Immutable
    data class IconSize(
        val small: Dp = 18.dp,
        val medium: Dp = 20.dp,
        val mediumLarge: Dp = 32.dp,
        val large: Dp = 56.dp,
        val extraLarge: Dp = 64.dp,
    )
}

internal val LocalWeatherDimensions = staticCompositionLocalOf { WeatherDimensions() }
