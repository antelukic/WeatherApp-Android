package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.domain.usecase.ObserveAnnouncedSevereWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitPreferencesUseCase
import com.lukic.weatherapp.core.domain.usecase.SetAnnouncedSevereWeatherUseCase
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Downloads the forecast for the position the app last got and announces new severe weather. */
internal class SevereWeatherSender
@Suppress("LongParameterList")
@Inject
constructor(
    private val weatherSource: NotificationWeatherSource,
    private val observeAnnouncedSevereWeather: ObserveAnnouncedSevereWeatherUseCase,
    private val setAnnouncedSevereWeather: SetAnnouncedSevereWeatherUseCase,
    private val observeUnitPreferences: ObserveUnitPreferencesUseCase,
    private val notifier: WeatherNotifier,
    private val clock: Clock,
) {
    suspend fun send(): SendResult = when (val weather = weatherSource.fetch(NotificationChannels.SEVERE_WEATHER)) {
        NotificationWeather.Skipped -> SendResult.Skipped

        NotificationWeather.Failed -> SendResult.Failed

        is NotificationWeather.Ready -> {
            val now = clock.instant()
            val check = checkSevereWeather(
                place = weather.current.locationName,
                coordinates = weather.coordinates,
                forecast = weather.forecast,
                now = now,
                announced = observeAnnouncedSevereWeather().first(),
            )
            check.alert?.let { notifier.postSevereWeather(it, observeUnitPreferences().first().speed, now) }
            setAnnouncedSevereWeather(check.announced)
            if (check.alert != null) SendResult.Sent else SendResult.Skipped
        }
    }
}
