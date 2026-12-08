package com.lukic.weatherapp.feature.home.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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
import com.lukic.weatherapp.core.ui.iconRes
import com.lukic.weatherapp.core.ui.labelRes

/** The hero card: condition icon, large temperature and condition name. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class) // MaterialShapes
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
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(dimensions.spacing.extraLarge),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.large),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = weather.temperature.formatDegrees(units.temperature),
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = HERO_TEMPERATURE_SIZE.sp,
                        lineHeight = HERO_TEMPERATURE_SIZE.sp,
                        fontWeight = FontWeight.Light,
                    ),
                )
                Text(text = conditionLabel, style = MaterialTheme.typography.titleLarge)
            }
            Box(
                modifier = Modifier
                    .size(dimensions.conditionBadgeSize)
                    .background(
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                        shape = MaterialShapes.Sunny.toShape(),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(weather.condition.iconRes(weather.isDay)),
                    contentDescription = null,
                    modifier = Modifier.size(dimensions.iconSize.extraLarge),
                )
            }
        }
    }
}

private const val HERO_TEMPERATURE_SIZE = 96
