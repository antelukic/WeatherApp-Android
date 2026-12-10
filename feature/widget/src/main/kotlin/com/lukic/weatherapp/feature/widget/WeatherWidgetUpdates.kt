package com.lukic.weatherapp.feature.widget

import android.content.Context
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.updateAll
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Keeps the home screen widgets current while the app runs. */
interface WeatherWidgetUpdates {
    /** Call once, when the app starts. */
    fun start()
}

internal class WeatherWidgetUpdatesImpl @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val source: WidgetWeatherSource,
    private val scheduler: WidgetRefreshScheduler,
) : WeatherWidgetUpdates {

    // Lives as long as the app process, like the weather it follows.
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun start() {
        scope.launch {
            // Applies changes to the refresh request after an app update, and restarts refreshes that were stopped.
            if (hasWidgets()) scheduler.ensureScheduled()
        }
        scope.launch {
            // Redraws the widgets as soon as the app downloads new weather or the units change.
            source.observe().collect {
                if (hasWidgets()) WeatherWidget().updateAll(context)
            }
        }
    }

    private suspend fun hasWidgets(): Boolean =
        GlanceAppWidgetManager(context).getGlanceIds(WeatherWidget::class.java).isNotEmpty()
}
