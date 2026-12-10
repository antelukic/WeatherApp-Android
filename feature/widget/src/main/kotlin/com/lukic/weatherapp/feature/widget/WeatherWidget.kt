package com.lukic.weatherapp.feature.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.util.Log
import android.widget.RemoteViews
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import com.lukic.weatherapp.feature.widget.di.WidgetEntryPoint
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.flow.first

/** The current location's weather on the home screen, in a small, medium or large layout as it's resized. */
internal class WeatherWidget : GlanceAppWidget() {

    // The exact size, so the artwork is drawn to fit with its rounded corners on every Android version.
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val weather = EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java)
            .weatherSource()
            .observe()
        // The first content is ready before the widget is drawn, so it never shows an empty frame.
        val initial = weather.first()
        val openApp = openAppIntent(context)
        provideContent {
            val current by weather.collectAsState(initial)
            WeatherWidgetContent(current, openApp)
        }
    }

    /** If the widget can't be drawn, it asks to open the app instead of showing an error; a tap does that. */
    override fun onCompositionError(context: Context, glanceId: GlanceId, appWidgetId: Int, throwable: Throwable) {
        Log.e(TAG, "Couldn't draw the weather widget", throwable)
        val fallback = RemoteViews(context.packageName, R.layout.widget_fallback)
        openAppIntent(context)?.let { intent ->
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            fallback.setOnClickPendingIntent(R.id.widget_fallback_text, pendingIntent)
        }
        AppWidgetManager.getInstance(context).updateAppWidget(appWidgetId, fallback)
    }

    private companion object {
        const val TAG = "WeatherWidget"
    }
}

/** Places [WeatherWidget] on the home screen, and downloads its weather in the background while one is placed. */
class WeatherWidgetReceiver : GlanceAppWidgetReceiver() {

    override val glanceAppWidget: GlanceAppWidget = WeatherWidget()

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduler(context).ensureScheduled()
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        scheduler(context).cancel()
    }

    private fun scheduler(context: Context) =
        EntryPointAccessors.fromApplication(context, WidgetEntryPoint::class.java).refreshScheduler()
}

/** Opens the app fresh, on the current location's page, whatever screen it was left on. */
private fun openAppIntent(context: Context): Intent? =
    context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
