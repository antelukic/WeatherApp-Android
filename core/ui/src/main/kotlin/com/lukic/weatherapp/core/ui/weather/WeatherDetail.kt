package com.lukic.weatherapp.core.ui.weather

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.res.stringResource
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.ui.R
import com.lukic.weatherapp.core.ui.format
import com.lukic.weatherapp.core.ui.formatPercent
import com.lukic.weatherapp.core.ui.labelRes
import java.text.NumberFormat
import kotlin.math.roundToInt
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

/** A single formatted detail value, ready to render. */
@Immutable
internal data class WeatherDetail(
    val key: String,
    @param:DrawableRes val icon: Int,
    val label: String,
    val value: String,
    val supportingText: String? = null,
)

/** Builds the detail tiles; values the provider didn't report are omitted. */
@Composable
internal fun weatherDetails(weather: CurrentWeather, units: UnitPreferences): ImmutableList<WeatherDetail> =
    listOfNotNull(
        WeatherDetail(
            key = "feels_like",
            icon = WeatherIcons.FeelsLike,
            label = stringResource(R.string.weather_detail_feels_like),
            value = weather.feelsLike.format(units.temperature),
        ),
        WeatherDetail(
            key = "humidity",
            icon = WeatherIcons.Humidity,
            label = stringResource(R.string.weather_detail_humidity),
            value = formatPercent(weather.humidity),
        ),
        WeatherDetail(
            key = "wind",
            icon = WeatherIcons.Wind,
            label = stringResource(R.string.weather_detail_wind),
            value = weather.windSpeed.format(units.speed),
        ),
        WeatherDetail(
            key = "pressure",
            icon = WeatherIcons.Pressure,
            label = stringResource(R.string.weather_detail_pressure),
            value = weather.pressure.format(units.pressure),
        ),
        weather.visibility?.let { visibility ->
            WeatherDetail(
                key = "visibility",
                icon = WeatherIcons.Visibility,
                label = stringResource(R.string.weather_detail_visibility),
                value = visibility.format(units.distance),
            )
        },
        weather.uvIndex?.let { uvIndex ->
            WeatherDetail(
                key = "uv_index",
                icon = WeatherIcons.UvIndex,
                label = stringResource(R.string.weather_detail_uv_index),
                value = NumberFormat.getIntegerInstance().format(uvIndex.value.roundToInt()),
                supportingText = stringResource(uvIndex.level.labelRes),
            )
        },
    ).toImmutableList()
