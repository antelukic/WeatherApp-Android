package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.domain.usecase.HasLocationPermissionUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveLastKnownLocationUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitPreferencesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.RefreshWeatherUseCase
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import java.time.Clock
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Outcome of one attempt to send the morning summary. */
internal enum class SendResult {
    Sent,

    /** Nothing to send: no location access, notifications blocked, or no position yet. Not worth retrying. */
    Skipped,

    /** The weather couldn't be downloaded; worth retrying. */
    Failed,
}

/** Downloads today's weather for the position the app last got and posts the morning summary. */
internal class MorningSummarySender
@Suppress("LongParameterList")
@Inject
constructor(
    private val hasLocationPermission: HasLocationPermissionUseCase,
    private val observeLastKnownLocation: ObserveLastKnownLocationUseCase,
    private val refreshWeather: RefreshWeatherUseCase,
    private val observeWeather: ObserveWeatherUseCase,
    private val observeUnitPreferences: ObserveUnitPreferencesUseCase,
    private val notifier: MorningSummaryNotifier,
    private val clock: Clock,
) {
    suspend fun send(): SendResult {
        val coordinates = observeLastKnownLocation().first()
        return when {
            // Without location access the stored position may be outdated, so nothing is sent until it's back.
            !hasLocationPermission() || !notifier.canNotify() || coordinates == null -> SendResult.Skipped

            refreshWeather(coordinates) is DataResult.Failure -> SendResult.Failed

            else -> post(coordinates)
        }
    }

    private suspend fun post(coordinates: Coordinates): SendResult {
        // A successful refresh stored both, so a missing one means the cache was cleared in between.
        val weather = observeWeather(coordinates).first()
        val forecast = weather?.forecast ?: return SendResult.Failed
        val summary = morningSummary(current = weather.current, forecast = forecast, now = clock.instant())
        notifier.post(summary, observeUnitPreferences().first().temperature)
        return SendResult.Sent
    }
}
