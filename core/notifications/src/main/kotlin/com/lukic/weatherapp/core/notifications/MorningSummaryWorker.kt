package com.lukic.weatherapp.core.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lukic.weatherapp.core.domain.usecase.ObserveNotificationSettingsUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Clock
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.flow.first

/** Sends the morning summary (see [runMorningSummary]), then schedules the next day's. */
@HiltWorker
internal class MorningSummaryWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val observeNotificationSettings: ObserveNotificationSettingsUseCase,
    private val sender: MorningSummarySender,
    private val scheduler: MorningSummaryScheduler,
    private val clock: Clock,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val settings = observeNotificationSettings().first()
        // Turning the summary off cancels its work; this only guards a run already under way.
        if (!settings.morningSummary) return Result.success()

        val scheduledAt = Instant.ofEpochMilli(inputData.getLong(KEY_SCHEDULED_AT, 0))
        val outcome =
            runMorningSummary(deadline = scheduledAt + SEND_DEADLINE, now = clock::instant, send = sender::send)
        return if (outcome == RunOutcome.Retry) {
            Result.retry()
        } else {
            scheduler.scheduleNext(settings.morningSummaryTime)
            Result.success()
        }
    }

    companion object {
        /** When this run was due, in epoch milliseconds. */
        const val KEY_SCHEDULED_AT = "scheduled_at"

        /** After this long past the chosen time it's no longer a morning summary, so the day is skipped. */
        val SEND_DEADLINE: Duration = Duration.ofHours(2)
    }
}

internal enum class RunOutcome {
    /** Sent, or skipped for the day; the next day's run can be scheduled. */
    Done,

    /** The download failed while there's still time; try again later. */
    Retry,
}

/**
 * One run of the morning summary. A run that starts after [deadline] (e.g. it waited hours for a connection)
 * sends nothing; a failed download is retried only while the deadline hasn't passed.
 */
internal suspend fun runMorningSummary(
    deadline: Instant,
    now: () -> Instant,
    send: suspend () -> SendResult,
): RunOutcome {
    if (now() >= deadline) return RunOutcome.Done
    val failed = send() == SendResult.Failed
    return if (failed && now() < deadline) RunOutcome.Retry else RunOutcome.Done
}
