package com.lukic.weatherapp.core.notifications

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.time.Clock
import java.time.Duration
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import javax.inject.Inject

/**
 * Schedules the morning summary as one run at a time: each run schedules the next day's, so the summary keeps to
 * the chosen time (a 24-hour periodic job would drift).
 */
internal class MorningSummaryScheduler @Inject constructor(
    private val workManager: WorkManager,
    private val clock: Clock,
) {
    /** (Re)starts the summary at the next [time], replacing whatever was scheduled (including a run under way). */
    fun schedule(time: LocalTime) = enqueue(time, ExistingWorkPolicy.REPLACE)

    /** Schedules the summary at the next [time] only if nothing is scheduled or running yet. */
    fun ensureScheduled(time: LocalTime) = enqueue(time, ExistingWorkPolicy.KEEP)

    /** From inside a run: queues the next day's run after the current one finishes. */
    fun scheduleNext(time: LocalTime) = enqueue(time, ExistingWorkPolicy.APPEND_OR_REPLACE)

    fun cancel() {
        workManager.cancelUniqueWork(WORK_NAME)
    }

    private fun enqueue(time: LocalTime, policy: ExistingWorkPolicy) {
        // The device's zone is read each time, so a change of time zone applies from the next scheduling.
        val now = clock.instant().atZone(ZoneId.systemDefault())
        val runAt = nextOccurrence(time, now)
        val request = OneTimeWorkRequestBuilder<MorningSummaryWorker>()
            .setInitialDelay(Duration.between(now, runAt))
            // Without a connection the run waits for one; if that's too late, the worker skips the day.
            .setConstraints(Constraints(requiredNetworkType = NetworkType.CONNECTED))
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, RETRY_DELAY)
            .setInputData(workDataOf(MorningSummaryWorker.KEY_SCHEDULED_AT to runAt.toInstant().toEpochMilli()))
            .build()
        workManager.enqueueUniqueWork(WORK_NAME, policy, request)
    }

    private companion object {
        const val WORK_NAME = "morning_summary"

        /** Retries come after 10, 20, 40 and 80 minutes, within the worker's 2-hour limit. */
        val RETRY_DELAY: Duration = Duration.ofMinutes(10)
    }
}

/** The first [time] strictly after [now], today or tomorrow, in [now]'s zone. */
internal fun nextOccurrence(time: LocalTime, now: ZonedDateTime): ZonedDateTime {
    val today = ZonedDateTime.of(now.toLocalDate(), time, now.zone)
    return if (today.isAfter(now)) today else ZonedDateTime.of(now.toLocalDate().plusDays(1), time, now.zone)
}
