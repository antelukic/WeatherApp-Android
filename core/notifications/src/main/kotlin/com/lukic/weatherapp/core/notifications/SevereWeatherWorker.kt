package com.lukic.weatherapp.core.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lukic.weatherapp.core.domain.usecase.ObserveNotificationSettingsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/** One severe weather check, every 3 hours (see [WeatherCheckScheduler]). */
@HiltWorker
internal class SevereWeatherWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val observeNotificationSettings: ObserveNotificationSettingsUseCase,
    private val sender: SevereWeatherSender,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Turning severe weather off cancels its work; this only guards a run already under way.
        if (!observeNotificationSettings().first().severeWeather) return Result.success()
        return if (shouldRetryCheck(sender.send(), runAttemptCount)) Result.retry() else Result.success()
    }
}
