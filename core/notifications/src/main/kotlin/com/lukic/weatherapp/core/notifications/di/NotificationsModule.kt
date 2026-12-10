package com.lukic.weatherapp.core.notifications.di

import android.content.Context
import androidx.work.WorkManager
import com.lukic.weatherapp.core.notifications.NotificationScheduling
import com.lukic.weatherapp.core.notifications.NotificationSchedulingImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface NotificationsBindsModule {
    // One instance, so start() launches its settings observer once.
    @Binds
    @Singleton
    fun bindNotificationScheduling(impl: NotificationSchedulingImpl): NotificationScheduling
}

@Module
@InstallIn(SingletonComponent::class)
internal object NotificationsModule {
    /** Uses the app's Hilt worker factory, configured by the Application (WorkManager starts on first use). */
    @Provides
    fun provideWorkManager(@ApplicationContext context: Context): WorkManager = WorkManager.getInstance(context)
}
