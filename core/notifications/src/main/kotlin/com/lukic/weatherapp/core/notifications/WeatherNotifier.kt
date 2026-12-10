package com.lukic.weatherapp.core.notifications

import android.annotation.SuppressLint
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.ui.R as UiR
import com.lukic.weatherapp.core.ui.labelRes
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Date
import javax.inject.Inject
import kotlin.math.roundToInt

/** Posts the weather notifications, one at a time per type: a new one replaces the previous of its type. */
internal class WeatherNotifier @Inject constructor(@param:ApplicationContext private val context: Context) {

    private val notificationManager = NotificationManagerCompat.from(context)

    /** Whether a notification on [channelId] would be shown: the app may post and the channel isn't blocked. */
    fun canNotify(channelId: String): Boolean = notificationManager.areNotificationsEnabled() &&
        notificationManager.getNotificationChannelCompat(channelId)?.importance !=
        NotificationManagerCompat.IMPORTANCE_NONE

    fun postMorningSummary(summary: MorningSummary, temperatureUnit: TemperatureUnit) {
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
        post(
            MORNING_SUMMARY_ID,
            notification(NotificationChannels.MORNING_SUMMARY, WeatherIcons.PartlyCloudyDay, title, text),
        )
    }

    fun postRainSoon(alert: RainSoonAlert) {
        val (titleRes, textRes, icon) = when (alert.precipitation) {
            Precipitation.Rain -> Triple(
                R.string.notification_rain_soon_title_rain,
                R.string.notification_rain_soon_text_rain,
                WeatherIcons.Rain,
            )

            Precipitation.Snow -> Triple(
                R.string.notification_rain_soon_title_snow,
                R.string.notification_rain_soon_text_snow,
                WeatherIcons.Snow,
            )

            Precipitation.Sleet -> Triple(
                R.string.notification_rain_soon_title_sleet,
                R.string.notification_rain_soon_text_sleet,
                WeatherIcons.Sleet,
            )
        }
        // The phone's time zone and 12/24-hour setting, like its clock.
        val time = DateFormat.getTimeFormat(context).format(Date.from(alert.startsAt))
        val chance = context.getString(UiR.string.unit_percent, alert.chance)
        val title = context.getString(titleRes, alert.place)
        val text = context.getString(textRes, time, chance)
        post(RAIN_SOON_ID, notification(NotificationChannels.RAIN_SOON, icon, title, text))
    }

    private fun notification(channelId: String, @DrawableRes icon: Int, title: String, text: String): Notification =
        NotificationCompat.Builder(context, channelId)
            .setSmallIcon(icon)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openAppIntent())
            .setAutoCancel(true)
            .build()

    // canNotify() is checked first; SecurityException still covers the permission being revoked in between.
    @SuppressLint("MissingPermission")
    private fun post(id: Int, notification: Notification) {
        // Channels may be missing if the process was started for this work before the app created them.
        NotificationChannels.create(context)
        try {
            notificationManager.notify(id, notification)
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
        const val RAIN_SOON_ID = 2
        const val LOG_TAG = "WeatherNotifier"
    }
}
