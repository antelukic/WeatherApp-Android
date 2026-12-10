package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.domain.usecase.HasLocationPermissionUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveLastKnownLocationUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.RefreshWeatherUseCase
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Outcome of one attempt to send a notification. */
internal enum class SendResult {
    Sent,

    /**
     * Nothing to send: no location access, notifications blocked, no position yet, or nothing worth announcing.
     * Not worth retrying.
     */
    Skipped,

    /** The weather couldn't be downloaded; worth retrying. */
    Failed,
}

/** The weather a notification is about, or why there's none. */
internal sealed interface NotificationWeather {
    data class Ready(
        /** The position the app last got, which the weather is for. */
        val coordinates: Coordinates,
        val current: CurrentWeather,
        val forecast: Forecast,
    ) : NotificationWeather

    /** See [SendResult.Skipped]. */
    data object Skipped : NotificationWeather

    /** See [SendResult.Failed]. */
    data object Failed : NotificationWeather
}

/** Downloads fresh weather for the position the app last got, if a notification on a channel could be shown. */
internal class NotificationWeatherSource @Inject constructor(
    private val hasLocationPermission: HasLocationPermissionUseCase,
    private val observeLastKnownLocation: ObserveLastKnownLocationUseCase,
    private val refreshWeather: RefreshWeatherUseCase,
    private val observeWeather: ObserveWeatherUseCase,
    private val notifier: WeatherNotifier,
) {
    suspend fun fetch(channelId: String): NotificationWeather {
        val coordinates = observeLastKnownLocation().first()
        return when {
            // Without location access the stored position may be outdated, so nothing is sent until it's back.
            !hasLocationPermission() || !notifier.canNotify(channelId) || coordinates == null ->
                NotificationWeather.Skipped

            refreshWeather(coordinates) is DataResult.Failure -> NotificationWeather.Failed

            else -> {
                // A successful refresh stored both, so a missing one means the cache was cleared in between.
                val weather = observeWeather(coordinates).first()
                val forecast = weather?.forecast
                if (forecast ==
                    null
                ) {
                    NotificationWeather.Failed
                } else {
                    NotificationWeather.Ready(coordinates, weather.current, forecast)
                }
            }
        }
    }
}
