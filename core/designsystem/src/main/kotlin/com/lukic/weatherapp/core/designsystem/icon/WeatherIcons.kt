package com.lukic.weatherapp.core.designsystem.icon

import androidx.annotation.DrawableRes
import com.lukic.weatherapp.core.designsystem.R

/**
 * Icon set of the app: Material Symbols Rounded bundled as vector drawables,
 * so they are crisp at any size, follow the theme tint and work offline.
 */
object WeatherIcons {
    // Weather conditions
    @DrawableRes val ClearDay = R.drawable.ic_sunny

    @DrawableRes val ClearNight = R.drawable.ic_clear_night

    @DrawableRes val PartlyCloudyDay = R.drawable.ic_partly_cloudy_day

    @DrawableRes val PartlyCloudyNight = R.drawable.ic_partly_cloudy_night

    @DrawableRes val Cloudy = R.drawable.ic_cloud

    @DrawableRes val Drizzle = R.drawable.ic_rainy_light

    @DrawableRes val Rain = R.drawable.ic_rainy

    @DrawableRes val Thunderstorm = R.drawable.ic_thunderstorm

    @DrawableRes val Snow = R.drawable.ic_weather_snowy

    @DrawableRes val Sleet = R.drawable.ic_weather_mix

    @DrawableRes val Fog = R.drawable.ic_foggy

    @DrawableRes val Haze = R.drawable.ic_mist

    @DrawableRes val Tornado = R.drawable.ic_tornado

    @DrawableRes val Wind = R.drawable.ic_air

    // Details
    @DrawableRes val FeelsLike = R.drawable.ic_thermostat

    @DrawableRes val Humidity = R.drawable.ic_humidity_percentage

    @DrawableRes val Pressure = R.drawable.ic_compress

    @DrawableRes val Visibility = R.drawable.ic_visibility

    @DrawableRes val UvIndex = R.drawable.ic_wb_sunny

    @DrawableRes val PrecipitationChance = R.drawable.ic_water_drop

    // States & actions
    @DrawableRes val Back = R.drawable.ic_arrow_back

    @DrawableRes val Clear = R.drawable.ic_close

    @DrawableRes val Delete = R.drawable.ic_delete

    @DrawableRes val DragHandle = R.drawable.ic_drag_handle

    @DrawableRes val Search = R.drawable.ic_search

    @DrawableRes val History = R.drawable.ic_history

    @DrawableRes val Save = R.drawable.ic_bookmark

    @DrawableRes val Saved = R.drawable.ic_bookmark_filled

    @DrawableRes val Location = R.drawable.ic_near_me

    @DrawableRes val MyLocation = R.drawable.ic_my_location

    @DrawableRes val LocationOff = R.drawable.ic_location_off

    @DrawableRes val LocationDisabled = R.drawable.ic_location_disabled

    @DrawableRes val Offline = R.drawable.ic_cloud_off

    @DrawableRes val Settings = R.drawable.ic_settings

    // Settings rows
    @DrawableRes val SavedPlaces = R.drawable.ic_location_on

    @DrawableRes val Notifications = R.drawable.ic_notifications

    @DrawableRes val Time = R.drawable.ic_schedule

    @DrawableRes val Theme = R.drawable.ic_palette

    @DrawableRes val Temperature = R.drawable.ic_thermostat

    @DrawableRes val Distance = R.drawable.ic_straighten

    @DrawableRes val Info = R.drawable.ic_info

    @DrawableRes val Licenses = R.drawable.ic_license

    /** Ends a row that opens another screen or a dialog. */
    @DrawableRes val ChevronForward = R.drawable.ic_chevron_right

    /** Ends a row that opens a website. */
    @DrawableRes val OpenInBrowser = R.drawable.ic_open_in_new
}
