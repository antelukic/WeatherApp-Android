package com.lukic.weatherapp.feature.widget

import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.LocationWeather
import com.lukic.weatherapp.core.model.weather.TemperatureRange
import com.lukic.weatherapp.core.model.weather.todayTemperatureRange
import java.time.Duration
import java.time.Instant

/** What the widget shows. */
internal sealed interface WidgetWeather {

    /** The app hasn't got a position with weather yet; it gets one while open. */
    data object NoLocation : WidgetWeather

    /** Location access is off, so the last position may be outdated; nothing is shown or downloaded until it's back. */
    data object NoLocationAccess : WidgetWeather

    data class Ready(
        val current: CurrentWeather,
        /** `null` while no forecast is cached. */
        val today: TemperatureRange?,
        /** The coming forecast steps, for the large size. */
        val hours: List<HourlyForecast>,
        val units: UnitPreferences,
        /** When the weather was downloaded, if that's long enough ago to say so; otherwise `null`. */
        val updatedAt: Instant?,
    ) : WidgetWeather
}

/** The widget's content at [now], for the position the app last got and its cached [weather]. */
internal fun widgetWeather(
    hasLocationAccess: Boolean,
    weather: LocationWeather?,
    units: UnitPreferences,
    now: Instant,
): WidgetWeather = when {
    !hasLocationAccess -> WidgetWeather.NoLocationAccess

    weather == null -> WidgetWeather.NoLocation

    else -> WidgetWeather.Ready(
        current = weather.current,
        today = weather.forecast?.let { todayTemperatureRange(weather.current, it, now) },
        hours = weather.forecast?.hourly.orEmpty().filter { it.time > now }.take(WIDGET_HOURS),
        units = units,
        updatedAt = weather.current.fetchedAt.takeIf { Duration.between(it, now) > SHOW_UPDATED_AFTER },
    )
}

/** Forecast steps in the large size's row. */
internal const val WIDGET_HOURS = 5

/** Weather older than this says when it was downloaded, e.g. after a while without a connection. */
private val SHOW_UPDATED_AFTER: Duration = Duration.ofHours(1)
