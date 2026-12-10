package com.lukic.weatherapp.core.notifications

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.lukic.weatherapp.core.model.settings.NotificationType
import java.time.Duration
import javax.inject.Inject

/** The forecast checks that run in the background every 3 hours while their notification is on. */
internal enum class WeatherCheck(
    val workName: String,
    val worker: Class<out ListenableWorker>,
    /** The notification this check sends. */
    val type: NotificationType,
) {
    RainSoon("rain_soon", RainSoonWorker::class.java, NotificationType.RainSoon),
    SevereWeather("severe_weather", SevereWeatherWorker::class.java, NotificationType.SevereWeather),
}

/** Runs each [WeatherCheck] every 3 hours while it's on. */
internal class WeatherCheckScheduler @Inject constructor(private val workManager: WorkManager) {

    /**
     * Starts [check], the first run right away. If it's already scheduled, keeps its timing and any run under way,
     * and only applies changes to the request (e.g. after an app update).
     */
    fun ensureScheduled(check: WeatherCheck) {
        val request = PeriodicWorkRequest.Builder(check.worker, CHECK_INTERVAL)
            // Without a connection a check waits for one.
            .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, RETRY_DELAY)
            .build()
        workManager.enqueueUniquePeriodicWork(check.workName, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun cancel(check: WeatherCheck) {
        workManager.cancelUniqueWork(check.workName)
    }

    private companion object {
        val CHECK_INTERVAL: Duration = Duration.ofHours(3)

        /** Retries come after 10 and 20 minutes (see [shouldRetryCheck]). */
        val RETRY_DELAY: Duration = Duration.ofMinutes(10)
    }
}
