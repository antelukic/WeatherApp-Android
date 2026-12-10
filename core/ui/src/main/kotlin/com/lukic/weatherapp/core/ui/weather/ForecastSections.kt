package com.lukic.weatherapp.core.ui.weather

import android.text.format.DateFormat
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.DailyForecast
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.ui.R
import com.lukic.weatherapp.core.ui.formatDegrees
import com.lukic.weatherapp.core.ui.formatPercent
import com.lukic.weatherapp.core.ui.iconRes
import com.lukic.weatherapp.core.ui.labelRes
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale

/**
 * The coming hours as a horizontally scrolling strip that settles on a whole hour. Every hour has the same
 * height, so the strip doesn't change height as hours with and without a rain chance scroll by.
 */
@Composable
internal fun HourlyForecastCard(
    hourly: List<HourlyForecast>,
    utcOffset: ZoneOffset,
    units: UnitPreferences,
    modifier: Modifier = Modifier,
) {
    val dimensions = WeatherTheme.dimensions
    val hourFormatter = rememberHourFormatter(utcOffset)
    val listState = rememberLazyListState()
    ForecastCard(modifier = modifier) {
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            state = listState,
            flingBehavior = rememberSnapFlingBehavior(listState, SnapPosition.Start),
            contentPadding = PaddingValues(dimensions.spacing.large),
            // Centered when every hour fits (large screens); scrolls otherwise.
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small, Alignment.CenterHorizontally),
        ) {
            items(hourly, key = { it.time.epochSecond }, contentType = { HOURLY_CONTENT_TYPE }) { hour ->
                HourlyForecastItem(hour = hour, time = hourFormatter.format(hour.time), units = units)
            }
        }
    }
}

@Composable
private fun HourlyForecastItem(
    hour: HourlyForecast,
    time: String,
    units: UnitPreferences,
    modifier: Modifier = Modifier,
) {
    val dimensions = WeatherTheme.dimensions
    val temperature = hour.temperature.formatDegrees(units.temperature)
    val condition = stringResource(hour.condition.labelRes)
    val precipitation = precipitationDescription(hour.precipitationChance)
    Column(
        // A shared minimum width keeps the columns evenly spaced whatever their content ("12 AM", "100%");
        // larger font sizes may still widen a column rather than wrap its text.
        modifier = modifier
            .widthIn(min = HOURLY_ITEM_WIDTH.dp)
            .clearAndSetSemantics {
                contentDescription = listOfNotNull(time, temperature, condition, precipitation).joinToString(", ")
            },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
    ) {
        // One line each, so every hour is as tall as the others.
        Text(
            text = time,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        Icon(
            painter = painterResource(hour.condition.iconRes(hour.isDay)),
            contentDescription = null,
            modifier = Modifier.size(dimensions.iconSize.mediumLarge),
        )
        Text(text = temperature, style = MaterialTheme.typography.titleLarge, maxLines = 1)
        PrecipitationChance(
            percent = hour.precipitationChance,
            style = MaterialTheme.typography.labelMedium,
            labeled = true,
            keepSpace = true,
        )
    }
}

/** The coming days, one row each. */
@Composable
internal fun DailyForecastCard(daily: List<DailyForecast>, units: UnitPreferences, modifier: Modifier = Modifier) {
    ForecastCard(modifier = modifier) {
        Column {
            daily.forEachIndexed { index, day ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = WeatherTheme.dimensions.spacing.large),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
                DailyForecastRow(day = day, units = units)
            }
        }
    }
}

@Composable
private fun DailyForecastRow(day: DailyForecast, units: UnitPreferences, modifier: Modifier = Modifier) {
    val dimensions = WeatherTheme.dimensions
    val weekday = day.date.dayOfWeek.getDisplayName(DateTextStyle.FULL, currentLocale())
    val condition = stringResource(day.condition.labelRes)
    val high = day.high.formatDegrees(units.temperature)
    val low = day.low.formatDegrees(units.temperature)
    val highLow = stringResource(R.string.weather_forecast_high_low_description, high, low)
    val precipitation = precipitationDescription(day.precipitationChance)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = dimensions.spacing.extraLarge, vertical = dimensions.spacing.large)
            .clearAndSetSemantics {
                contentDescription = listOfNotNull(weekday, condition, highLow, precipitation).joinToString(", ")
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
    ) {
        Text(
            text = weekday,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        PrecipitationChance(percent = day.precipitationChance)
        Icon(
            painter = painterResource(day.condition.iconRes(isDay = true)),
            contentDescription = null,
            modifier = Modifier.size(dimensions.iconSize.mediumLarge),
        )
        Text(text = high, style = MaterialTheme.typography.titleMedium)
        Text(
            text = low,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * A water drop and the chance of precipitation ("Rain 60%" when [labeled]); nothing when there is no chance, or
 * an invisible placeholder of the same height with [keepSpace].
 */
@Composable
private fun PrecipitationChance(
    percent: Int,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.labelLarge,
    labeled: Boolean = false,
    keepSpace: Boolean = false,
) {
    if (percent <= 0 && !keepSpace) return
    val dimensions = WeatherTheme.dimensions
    val chance = formatPercent(percent.coerceAtLeast(0))
    Row(
        modifier = if (percent > 0) modifier else modifier.alpha(0f),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall),
    ) {
        Icon(
            painter = painterResource(WeatherIcons.PrecipitationChance),
            contentDescription = null,
            modifier = Modifier.size(dimensions.iconSize.small),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = if (labeled) stringResource(R.string.weather_forecast_rain_chance, chance) else chance,
            style = style,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
        )
    }
}

@Composable
private fun ForecastCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        content()
    }
}

/** "60% chance of precipitation", or `null` when there is no chance. */
@Composable
private fun precipitationDescription(percent: Int): String? = if (percent >
    0
) {
    stringResource(R.string.weather_forecast_precipitation_description, formatPercent(percent))
} else {
    null
}

/** Hours in the location's time zone, following the user's 12/24-hour setting ("3 PM" or "15:00"). */
@Composable
private fun rememberHourFormatter(utcOffset: ZoneOffset): DateTimeFormatter {
    val context = LocalContext.current
    val locale = currentLocale()
    val is24Hour = DateFormat.is24HourFormat(context)
    return remember(locale, utcOffset, is24Hour) {
        val pattern = DateFormat.getBestDateTimePattern(locale, if (is24Hour) "Hm" else "ha")
        DateTimeFormatter.ofPattern(pattern, locale).withZone(utcOffset)
    }
}

@Composable
private fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

/** Width of one hour in the hourly strip; fits the widest content, such as "12 AM" or "Rain 100%". */
private const val HOURLY_ITEM_WIDTH = 80

/** The one item kind of the hourly row. */
private const val HOURLY_CONTENT_TYPE = "hour"
