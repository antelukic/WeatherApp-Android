package com.lukic.weatherapp.core.notifications

import android.content.Context
import androidx.annotation.VisibleForTesting
import com.lukic.weatherapp.core.domain.usecase.ObserveNotificationSettingsUseCase
import com.lukic.weatherapp.core.model.settings.isOn
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.withIndex
import kotlinx.coroutines.launch

internal class NotificationSchedulingImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val observeNotificationSettings: ObserveNotificationSettingsUseCase,
    private val morningSummaryScheduler: MorningSummaryScheduler,
    private val weatherCheckScheduler: WeatherCheckScheduler,
) : NotificationScheduling {

    // Lives as long as the app process, like the settings it follows.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun start() {
        scope.launch { NotificationChannels.create(context) }
        scope.launch { followMorningSummary() }
        WeatherCheck.entries.forEach { check -> scope.launch { followCheck(check) } }
    }

    @VisibleForTesting
    internal suspend fun followMorningSummary() {
        observeNotificationSettings()
            .map { it.morningSummary to it.morningSummaryTime }
            .distinctUntilChanged()
            .withIndex()
            .collect { (index, setting) ->
                val (enabled, time) = setting
                when {
                    !enabled -> morningSummaryScheduler.cancel()

                    // The stored settings at process start. WorkManager may have started the process to run the
                    // summary, so replacing it would cancel that run; only make sure one is scheduled.
                    index == 0 -> morningSummaryScheduler.ensureScheduled(time)

                    // The user changed the time or turned the summary on.
                    else -> morningSummaryScheduler.schedule(time)
                }
            }
    }

    /** Runs [check] while its notification is on. */
    @VisibleForTesting
    internal suspend fun followCheck(check: WeatherCheck) {
        observeNotificationSettings()
            .map { it.isOn(check.type) }
            .distinctUntilChanged()
            .collect { on ->
                if (on) weatherCheckScheduler.ensureScheduled(check) else weatherCheckScheduler.cancel(check)
            }
    }
}
