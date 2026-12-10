package com.lukic.weatherapp.core.model.settings

import java.time.LocalTime

/** Which weather notifications the user wants. Every type is off until the user turns it on. */
data class NotificationSettings(
    val morningSummary: Boolean = false,
    /** When the morning summary arrives, in the device's time zone. */
    val morningSummaryTime: LocalTime = DEFAULT_MORNING_SUMMARY_TIME,
    /** An alert when rain or snow is likely in the next few hours. */
    val rainSoon: Boolean = false,
    /** An alert for thunderstorms, heavy rain or snow and strong wind in the next 12 hours. */
    val severeWeather: Boolean = false,
) {
    companion object {
        val DEFAULT_MORNING_SUMMARY_TIME: LocalTime = LocalTime.of(7, 0)
    }
}

/** Whether the user turned on notifications of [type]. */
fun NotificationSettings.isOn(type: NotificationType): Boolean = when (type) {
    NotificationType.MorningSummary -> morningSummary
    NotificationType.RainSoon -> rainSoon
    NotificationType.SevereWeather -> severeWeather
}

/** Whether any notification is turned on. */
val NotificationSettings.anyOn: Boolean
    get() = NotificationType.entries.any(::isOn)
