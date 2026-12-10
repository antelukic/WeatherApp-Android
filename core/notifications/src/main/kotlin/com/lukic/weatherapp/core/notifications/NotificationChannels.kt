package com.lukic.weatherapp.core.notifications

import android.content.Context
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationManagerCompat
import com.lukic.weatherapp.core.model.settings.NotificationType

/** One channel per notification type, so users can change each one's sound or block it in system settings. */
internal object NotificationChannels {
    val MORNING_SUMMARY = NotificationType.MorningSummary.channelId
    val RAIN_SOON = NotificationType.RainSoon.channelId

    /** Creates the channels, or updates their names after a language change; safe to call repeatedly. */
    fun create(context: Context) {
        val morningSummary = NotificationChannelCompat
            .Builder(MORNING_SUMMARY, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName(context.getString(R.string.notification_channel_morning_summary))
            .setDescription(context.getString(R.string.notification_channel_morning_summary_description))
            .build()
        val rainSoon = NotificationChannelCompat
            .Builder(RAIN_SOON, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName(context.getString(R.string.notification_channel_rain_soon))
            .setDescription(context.getString(R.string.notification_channel_rain_soon_description))
            .build()
        NotificationManagerCompat.from(context).createNotificationChannelsCompat(listOf(morningSummary, rainSoon))
    }
}
