package com.lukic.weatherapp.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.lukic.weatherapp.core.designsystem.R

private fun robotoFlex(weight: FontWeight) = Font(
    resId = R.font.roboto_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/** Roboto Flex is a variable font: every weight below is served from the same bundled file. */
private val RobotoFlex = FontFamily(
    robotoFlex(FontWeight.Light),
    robotoFlex(FontWeight.Normal),
    robotoFlex(FontWeight.Medium),
    robotoFlex(FontWeight.SemiBold),
    robotoFlex(FontWeight.Bold),
)

private fun TextStyle.withBrandFont() = copy(fontFamily = RobotoFlex)

/** The Material 3 type scale set in Roboto Flex. */
internal val WeatherTypography: Typography = Typography().run {
    copy(
        displayLarge = displayLarge.withBrandFont(),
        displayMedium = displayMedium.withBrandFont(),
        displaySmall = displaySmall.withBrandFont(),
        headlineLarge = headlineLarge.withBrandFont(),
        headlineMedium = headlineMedium.withBrandFont(),
        headlineSmall = headlineSmall.withBrandFont(),
        titleLarge = titleLarge.withBrandFont(),
        titleMedium = titleMedium.withBrandFont(),
        titleSmall = titleSmall.withBrandFont(),
        bodyLarge = bodyLarge.withBrandFont(),
        bodyMedium = bodyMedium.withBrandFont(),
        bodySmall = bodySmall.withBrandFont(),
        labelLarge = labelLarge.withBrandFont(),
        labelMedium = labelMedium.withBrandFont(),
        labelSmall = labelSmall.withBrandFont(),
    )
}
