package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.model.settings.NotificationType

/** The system notification channel of each type, e.g. for settings to tell whether the user blocked it. */
val NotificationType.channelId: String
    get() = when (this) {
        NotificationType.MorningSummary -> "morning_summary"
        NotificationType.RainSoon -> "rain_soon"
        NotificationType.SevereWeather -> "severe_weather"
    }
