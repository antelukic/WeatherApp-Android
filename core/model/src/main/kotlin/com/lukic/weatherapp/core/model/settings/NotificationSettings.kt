package com.lukic.weatherapp.core.model.settings

import java.time.LocalTime

/** Which weather notifications the user wants. Every type is off until the user turns it on. */
data class NotificationSettings(
    val morningSummary: Boolean = false,
    /** When the morning summary arrives, in the device's time zone. */
    val morningSummaryTime: LocalTime = DEFAULT_MORNING_SUMMARY_TIME,
    /** An alert when rain or snow is likely in the next few hours. */
    val rainSoon: Boolean = false,
) {
    companion object {
        val DEFAULT_MORNING_SUMMARY_TIME: LocalTime = LocalTime.of(7, 0)
    }
}
