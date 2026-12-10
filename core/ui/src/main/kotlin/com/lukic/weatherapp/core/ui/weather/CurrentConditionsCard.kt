package com.lukic.weatherapp.core.ui.weather

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.ui.format
import com.lukic.weatherapp.core.ui.formatDegrees
import com.lukic.weatherapp.core.ui.labelRes

/** The hero card: large temperature and condition name over animated artwork of the condition. */
@Composable
internal fun CurrentConditionsCard(weather: CurrentWeather, units: UnitPreferences, modifier: Modifier = Modifier) {
    val conditionLabel = stringResource(weather.condition.labelRes)
    val temperature = weather.temperature.format(units.temperature)
    val dimensions = WeatherTheme.dimensions

    Card(
        modifier = modifier
            .fillMaxWidth()
            // Read as one sentence by screen readers: "21°C, Partly cloudy".
            .clearAndSetSemantics { contentDescription = "$temperature, $conditionLabel" },
        shape = MaterialTheme.shapes.extraLarge,
        // The artwork is the background, the same in light and dark theme.
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent,
            contentColor = WeatherCardContentColor,
        ),
    ) {
        Box {
            WeatherCardAtmosphere(
                condition = weather.condition,
                isDay = weather.isDay,
                modifier = Modifier.matchParentSize(),
            )
            // Keeps the white text readable where a long temperature or a large font reaches the artwork.
            val shadow = rememberWeatherCardTextShadow()
            Column(modifier = Modifier.fillMaxWidth().padding(dimensions.spacing.extraLarge)) {
                Text(
                    text = weather.temperature.formatDegrees(units.temperature),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = HERO_TEMPERATURE_SIZE.sp,
                        lineHeight = HERO_TEMPERATURE_SIZE.sp,
                        fontWeight = FontWeight.Light,
                        shadow = shadow,
                    ),
                )
                Text(text = conditionLabel, style = MaterialTheme.typography.titleLarge.copy(shadow = shadow))
            }
        }
    }
}

private const val HERO_TEMPERATURE_SIZE = 96
