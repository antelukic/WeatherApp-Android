package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.domain.usecase.ObserveAnnouncedRainUseCase
import com.lukic.weatherapp.core.domain.usecase.SetAnnouncedRainUseCase
import java.time.Clock
import java.time.ZoneId
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Downloads the forecast for the position the app last got and announces rain or snow in the next step. */
internal class RainSoonSender @Inject constructor(
    private val weatherSource: NotificationWeatherSource,
    private val observeAnnouncedRain: ObserveAnnouncedRainUseCase,
    private val setAnnouncedRain: SetAnnouncedRainUseCase,
    private val notifier: WeatherNotifier,
    private val clock: Clock,
) {
    suspend fun send(): SendResult = when (val weather = weatherSource.fetch(NotificationChannels.RAIN_SOON)) {
        NotificationWeather.Skipped -> SendResult.Skipped

        NotificationWeather.Failed -> SendResult.Failed

        is NotificationWeather.Ready -> {
            val check = checkRainSoon(
                place = weather.current.locationName,
                coordinates = weather.coordinates,
                forecast = weather.forecast,
                now = clock.instant(),
                // The injected clock is UTC; quiet hours follow the phone's time zone.
                zone = ZoneId.systemDefault(),
                announced = observeAnnouncedRain().first(),
            )
            check.alert?.let(notifier::postRainSoon)
            setAnnouncedRain(check.announced)
            if (check.alert != null) SendResult.Sent else SendResult.Skipped
        }
    }
}
