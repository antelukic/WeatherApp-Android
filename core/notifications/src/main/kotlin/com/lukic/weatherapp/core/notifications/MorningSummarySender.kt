package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.domain.usecase.ObserveUnitPreferencesUseCase
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Downloads today's weather for the position the app last got and posts the morning summary. */
internal class MorningSummarySender @Inject constructor(
    private val weatherSource: NotificationWeatherSource,
    private val observeUnitPreferences: ObserveUnitPreferencesUseCase,
    private val notifier: WeatherNotifier,
    private val clock: Clock,
) {
    suspend fun send(): SendResult = when (val weather = weatherSource.fetch(NotificationChannels.MORNING_SUMMARY)) {
        NotificationWeather.Skipped -> SendResult.Skipped

        NotificationWeather.Failed -> SendResult.Failed

        is NotificationWeather.Ready -> {
            val summary = morningSummary(current = weather.current, forecast = weather.forecast, now = clock.instant())
            notifier.postMorningSummary(summary, observeUnitPreferences().first().temperature)
            SendResult.Sent
        }
    }
}
