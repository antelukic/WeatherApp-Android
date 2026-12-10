package com.lukic.weatherapp.core.notifications

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import javax.inject.Inject

/** Runs the rain-soon check every 3 hours while it's on. */
internal class RainSoonScheduler @Inject constructor(private val workManager: WorkManager) {

    /**
     * Starts the checks, the first one right away. If they're already scheduled, keeps their timing and any run
     * under way, and only applies changes to the request (e.g. after an app update).
     */
    fun ensureScheduled() {
        val request = PeriodicWorkRequestBuilder<RainSoonWorker>(CHECK_INTERVAL)
            // Without a connection a check waits for one.
            .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, RETRY_DELAY)
            .build()
        workManager.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun cancel() {
        workManager.cancelUniqueWork(WORK_NAME)
    }

    private companion object {
        const val WORK_NAME = "rain_soon"

        val CHECK_INTERVAL: Duration = Duration.ofHours(3)

        /** Retries come after 10 and 20 minutes. */
        val RETRY_DELAY: Duration = Duration.ofMinutes(10)
    }
}
