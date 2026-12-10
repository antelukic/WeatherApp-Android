package com.lukic.weatherapp.core.notifications

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.ui.R as UiR
import com.lukic.weatherapp.core.ui.labelRes
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.math.roundToInt

/** Posts the morning summary notification. */
internal class MorningSummaryNotifier @Inject constructor(@param:ApplicationContext private val context: Context) {

    private val notificationManager = NotificationManagerCompat.from(context)

    /** Whether a summary would be shown: the app may post notifications and the channel isn't blocked. */
    fun canNotify(): Boolean = notificationManager.areNotificationsEnabled() &&
        notificationManager.getNotificationChannelCompat(NotificationChannels.MORNING_SUMMARY)
            ?.importance != NotificationManagerCompat.IMPORTANCE_NONE

    // canNotify() is checked first; SecurityException still covers the permission being revoked in between.
    @SuppressLint("MissingPermission")
    fun post(summary: MorningSummary, temperatureUnit: TemperatureUnit) {
        NotificationChannels.create(context)
        val title = context.getString(
            R.string.notification_morning_summary_title,
            summary.place,
            summary.temperature.degrees(temperatureUnit),
            context.getString(summary.condition.labelRes),
        )
        val low = summary.low.degrees(temperatureUnit)
        val high = summary.high.degrees(temperatureUnit)
        val text = if (summary.precipitationChance > 0) {
            val chance = context.getString(UiR.string.unit_percent, summary.precipitationChance)
            context.getString(R.string.notification_morning_summary_text, low, high, chance)
        } else {
            context.getString(R.string.notification_morning_summary_text_dry, low, high)
        }
        val notification = NotificationCompat.Builder(context, NotificationChannels.MORNING_SUMMARY)
            .setSmallIcon(WeatherIcons.PartlyCloudyDay)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openAppIntent())
            .setAutoCancel(true)
            .build()
        try {
            notificationManager.notify(MORNING_SUMMARY_ID, notification)
        } catch (e: SecurityException) {
            Log.w(LOG_TAG, "Notification permission revoked before posting", e)
        }
    }

    private fun Temperature.degrees(unit: TemperatureUnit): String =
        context.getString(UiR.string.unit_degrees, valueIn(unit).roundToInt())

    /** Opens the app fresh, so it shows the home screen on the current-location page. */
    private fun openAppIntent(): PendingIntent? {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            ?: return null
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    }

    private companion object {
        const val MORNING_SUMMARY_ID = 1
        const val LOG_TAG = "MorningSummary"
    }
}
