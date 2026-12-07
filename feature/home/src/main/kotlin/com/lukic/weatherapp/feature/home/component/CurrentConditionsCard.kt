package com.lukic.weatherapp.feature.home.component

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.ui.format
import com.lukic.weatherapp.core.ui.formatDegrees
import com.lukic.weatherapp.core.ui.iconRes
import com.lukic.weatherapp.core.ui.labelRes
import com.lukic.weatherapp.feature.home.R

/** The hero card: condition icon, large temperature, condition name and the day's range. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class) // MaterialShapes
@Composable
internal fun CurrentConditionsCard(weather: CurrentWeather, units: UnitPreferences, modifier: Modifier = Modifier) {
    val conditionLabel = stringResource(weather.condition.labelRes)
    val temperature = weather.temperature.format(units.temperature)
    val high = weather.maxTemperature.formatDegrees(units.temperature)
    val low = weather.minTemperature.formatDegrees(units.temperature)
    val highLow = stringResource(R.string.home_high_low, high, low)
    val dimensions = WeatherTheme.dimensions

    Card(
        modifier = modifier
            .fillMaxWidth()
            // Read as one sentence by screen readers: "21°C, Partly cloudy, H 24° · L 16°".
            .clearAndSetSemantics { contentDescription = "$temperature, $conditionLabel, $highLow" },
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
                Row(
                    modifier = Modifier.padding(top = dimensions.spacing.small),
                    horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
                ) {
                    TemperatureBound(icon = WeatherIcons.High, label = R.string.home_high, value = high)
                    TemperatureBound(icon = WeatherIcons.Low, label = R.string.home_low, value = low)
                }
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

@Composable
private fun TemperatureBound(
    @DrawableRes icon: Int,
    @StringRes label: Int,
    value: String,
    modifier: Modifier = Modifier,
) {
    val description = stringResource(label)
    Row(
        modifier = modifier.semantics(mergeDescendants = true) { contentDescription = "$description $value" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            modifier = Modifier.size(WeatherTheme.dimensions.iconSize.small),
        )
        Text(text = value, style = MaterialTheme.typography.titleMedium)
    }
}

private const val HERO_TEMPERATURE_SIZE = 96
