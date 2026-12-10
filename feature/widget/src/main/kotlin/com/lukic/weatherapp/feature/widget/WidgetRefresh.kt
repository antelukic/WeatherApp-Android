package com.lukic.weatherapp.feature.widget

import android.content.Context
import androidx.glance.appwidget.updateAll
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.lukic.weatherapp.core.domain.usecase.HasLocationPermissionUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveLastKnownLocationUseCase
import com.lukic.weatherapp.core.domain.usecase.RefreshWeatherUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.time.Duration
import javax.inject.Inject
import kotlinx.coroutines.flow.first

/** Downloads the weather for the position the app last got while widgets are placed, every 30 minutes. */
internal class WidgetRefreshScheduler @Inject constructor(private val workManager: WorkManager) {

    /** Starts the refreshes, the first right away. If they already run, keeps their timing and any run under way. */
    fun ensureScheduled() {
        val request = PeriodicWorkRequest.Builder(WidgetRefreshWorker::class.java, REFRESH_INTERVAL).build()
        workManager.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }

    fun cancel() {
        workManager.cancelUniqueWork(WORK_NAME)
    }

    internal companion object {
        const val WORK_NAME = "widget_refresh"
        val REFRESH_INTERVAL: Duration = Duration.ofMinutes(30)
    }
}

/**
 * One widget refresh (see [WidgetRefreshScheduler]). Runs without a connection too: the download then fails, and the
 * widget is still redrawn, so it says when its weather is from once that's long ago.
 */
@HiltWorker
internal class WidgetRefreshWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val hasLocationPermission: HasLocationPermissionUseCase,
    private val observeLastKnownLocation: ObserveLastKnownLocationUseCase,
    private val refreshWeather: RefreshWeatherUseCase,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val coordinates = observeLastKnownLocation().first()
        // Without location access the stored position may be outdated, so nothing is downloaded until it's back.
        // A failed download is retried at the next refresh.
        if (hasLocationPermission() && coordinates != null) refreshWeather(coordinates)
        WeatherWidget().updateAll(applicationContext)
        return Result.success()
    }
}
