package com.lukic.weatherapp.core.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lukic.weatherapp.core.domain.usecase.ObserveNotificationSettingsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first

/** One rain-soon check, every 3 hours (see [WeatherCheckScheduler]). */
@HiltWorker
internal class RainSoonWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val observeNotificationSettings: ObserveNotificationSettingsUseCase,
    private val sender: RainSoonSender,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // Turning rain soon off cancels its work; this only guards a run already under way.
        if (!observeNotificationSettings().first().rainSoon) return Result.success()
        return if (shouldRetryCheck(sender.send(), runAttemptCount)) Result.retry() else Result.success()
    }
}

/**
 * A failed download is retried twice (after about 10 and 20 minutes, see [WeatherCheckScheduler]); after that the
 * next 3-hour check tries again.
 */
internal fun shouldRetryCheck(result: SendResult, runAttemptCount: Int) =
    result == SendResult.Failed && runAttemptCount < MAX_RETRIES

private const val MAX_RETRIES = 2
