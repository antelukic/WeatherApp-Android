package com.lukic.weatherapp.core.notifications

import android.annotation.SuppressLint
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.text.format.DateFormat
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.annotation.VisibleForTesting
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.model.notification.SevereWeatherType
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.ui.R as UiR
import com.lukic.weatherapp.core.ui.formatRes
import com.lukic.weatherapp.core.ui.labelRes
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.Instant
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
        val chance = context.getString(UiR.string.unit_percent, alert.chance)
        val title = context.getString(titleRes, alert.place)
        val text = context.getString(textRes, time(alert.startsAt), chance)
        post(RAIN_SOON_ID, notification(NotificationChannels.RAIN_SOON, icon, title, text))
    }

    /**
     * One event: its own title and text. Several: a summary title and one line each, shown when expanded. The
     * notification removes itself once the events are over ([now] is the current time).
     */
    fun postSevereWeather(alert: SevereWeatherAlert, speedUnit: SpeedUnit, now: Instant) {
        post(SEVERE_WEATHER_ID, severeWeatherNotification(alert, speedUnit, now))
    }

    @VisibleForTesting
    internal fun severeWeatherNotification(
        alert: SevereWeatherAlert,
        speedUnit: SpeedUnit,
        now: Instant,
    ): Notification {
        val single = alert.events.singleOrNull()
        val title: String
        val text: String
        if (single != null) {
            title = context.getString(single.type.titleRes, alert.place)
            text = when (single.type) {
                SevereWeatherType.StrongWind ->
                    context.getString(
                        R.string.notification_severe_text_gusts,
                        time(single.startsAt),
                        single.gusts(speedUnit),
                    )

                else -> context.getString(
                    R.string.notification_severe_text_chance,
                    time(single.startsAt),
                    single.chance(),
                )
            }
        } else {
            title = context.getString(R.string.notification_severe_title_several, alert.place)
            text = alert.events.joinToString("\n") { event ->
                val detail = if (event.type == SevereWeatherType.StrongWind) event.gusts(speedUnit) else event.chance()
                context.getString(event.type.lineRes, time(event.startsAt), detail)
            }
        }
        val icon = when (alert.events.first().type) {
            SevereWeatherType.Thunderstorm -> WeatherIcons.Thunderstorm
            SevereWeatherType.HeavyRain -> WeatherIcons.Rain
            SevereWeatherType.HeavySnow -> WeatherIcons.Snow
            SevereWeatherType.StrongWind -> WeatherIcons.Wind
        }
        return notification(NotificationChannels.SEVERE_WEATHER, icon, title, text) {
            setTimeoutAfter(Duration.between(now, alert.endsAt).toMillis().coerceAtLeast(1))
        }
    }

    private fun SevereWeatherEvent.chance() = context.getString(UiR.string.unit_percent, chance)

    private fun SevereWeatherEvent.gusts(unit: SpeedUnit) =
        context.getString(unit.formatRes, gust.valueIn(unit).roundToInt())

    /** The phone's time zone and 12/24-hour setting, like its clock. */
    private fun time(instant: Instant): String = DateFormat.getTimeFormat(context).format(Date.from(instant))

    private fun notification(
        channelId: String,
        @DrawableRes icon: Int,
        title: String,
        text: String,
        configure: NotificationCompat.Builder.() -> Unit = {},
    ): Notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(icon)
        .setContentTitle(title)
        .setContentText(text)
        // Shows every line of a longer text when expanded.
        .setStyle(NotificationCompat.BigTextStyle().bigText(text))
        .setContentIntent(openAppIntent())
        .setAutoCancel(true)
        .apply(configure)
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

    private val SevereWeatherType.titleRes
        get() = when (this) {
            SevereWeatherType.Thunderstorm -> R.string.notification_severe_title_thunderstorm
            SevereWeatherType.HeavyRain -> R.string.notification_severe_title_heavy_rain
            SevereWeatherType.HeavySnow -> R.string.notification_severe_title_heavy_snow
            SevereWeatherType.StrongWind -> R.string.notification_severe_title_strong_wind
        }

    private val SevereWeatherType.lineRes
        get() = when (this) {
            SevereWeatherType.Thunderstorm -> R.string.notification_severe_line_thunderstorm
            SevereWeatherType.HeavyRain -> R.string.notification_severe_line_heavy_rain
            SevereWeatherType.HeavySnow -> R.string.notification_severe_line_heavy_snow
            SevereWeatherType.StrongWind -> R.string.notification_severe_line_strong_wind
        }

    private companion object {
        const val MORNING_SUMMARY_ID = 1
        const val RAIN_SOON_ID = 2
        const val SEVERE_WEATHER_ID = 3
        const val LOG_TAG = "WeatherNotifier"
    }
}
