package com.lukic.weatherapp

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.lukic.weatherapp.core.notifications.NotificationScheduling
import com.lukic.weatherapp.feature.widget.WeatherWidgetUpdates
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class WeatherApplication :
    Application(),
    Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var notificationScheduling: NotificationScheduling

    @Inject
    lateinit var weatherWidgetUpdates: WeatherWidgetUpdates

    // Workers get their dependencies from Hilt; the default initializer is removed in the manifest.
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(workerFactory).build()

    override fun onCreate() {
        super.onCreate()
        notificationScheduling.start()
        weatherWidgetUpdates.start()
    }
}
