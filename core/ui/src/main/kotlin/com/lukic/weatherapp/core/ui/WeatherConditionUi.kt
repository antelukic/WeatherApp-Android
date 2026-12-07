package com.lukic.weatherapp.core.ui

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.model.weather.UvLevel
import com.lukic.weatherapp.core.model.weather.WeatherCondition

/** The icon representing this condition, with day/night variants where they differ. */
@DrawableRes
fun WeatherCondition.iconRes(isDay: Boolean): Int = when (this) {
    WeatherCondition.Clear -> if (isDay) WeatherIcons.ClearDay else WeatherIcons.ClearNight
    WeatherCondition.PartlyCloudy -> if (isDay) WeatherIcons.PartlyCloudyDay else WeatherIcons.PartlyCloudyNight
    WeatherCondition.Cloudy, WeatherCondition.Unknown -> WeatherIcons.Cloudy
    WeatherCondition.Drizzle -> WeatherIcons.Drizzle
    WeatherCondition.Rain -> WeatherIcons.Rain
    WeatherCondition.Thunderstorm -> WeatherIcons.Thunderstorm
    WeatherCondition.Snow -> WeatherIcons.Snow
    WeatherCondition.Sleet -> WeatherIcons.Sleet
    WeatherCondition.Fog -> WeatherIcons.Fog
    WeatherCondition.Haze -> WeatherIcons.Haze
    WeatherCondition.Squall -> WeatherIcons.Wind
    WeatherCondition.Tornado -> WeatherIcons.Tornado
}

/** Localized, human-readable name of this condition. */
@get:StringRes
val WeatherCondition.labelRes: Int
    get() = when (this) {
        WeatherCondition.Clear -> R.string.condition_clear
        WeatherCondition.PartlyCloudy -> R.string.condition_partly_cloudy
        WeatherCondition.Cloudy -> R.string.condition_cloudy
        WeatherCondition.Drizzle -> R.string.condition_drizzle
        WeatherCondition.Rain -> R.string.condition_rain
        WeatherCondition.Thunderstorm -> R.string.condition_thunderstorm
        WeatherCondition.Snow -> R.string.condition_snow
        WeatherCondition.Sleet -> R.string.condition_sleet
        WeatherCondition.Fog -> R.string.condition_fog
        WeatherCondition.Haze -> R.string.condition_haze
        WeatherCondition.Squall -> R.string.condition_squall
        WeatherCondition.Tornado -> R.string.condition_tornado
        WeatherCondition.Unknown -> R.string.condition_unknown
    }

@get:StringRes
val UvLevel.labelRes: Int
    get() = when (this) {
        UvLevel.Low -> R.string.uv_level_low
        UvLevel.Moderate -> R.string.uv_level_moderate
        UvLevel.High -> R.string.uv_level_high
        UvLevel.VeryHigh -> R.string.uv_level_very_high
        UvLevel.Extreme -> R.string.uv_level_extreme
    }
