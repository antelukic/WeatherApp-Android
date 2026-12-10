package com.lukic.weatherapp.core.notifications

/** Keeps the background notification work in line with the user's notification settings. */
interface NotificationScheduling {
    /** Call once when the app starts: sets up the channels, then (re)schedules or cancels as the settings change. */
    fun start()
}
