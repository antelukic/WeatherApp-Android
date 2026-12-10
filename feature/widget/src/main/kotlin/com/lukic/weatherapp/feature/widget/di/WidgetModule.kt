package com.lukic.weatherapp.feature.widget.di

import com.lukic.weatherapp.feature.widget.WeatherWidgetUpdates
import com.lukic.weatherapp.feature.widget.WeatherWidgetUpdatesImpl
import com.lukic.weatherapp.feature.widget.WidgetRefreshScheduler
import com.lukic.weatherapp.feature.widget.WidgetWeatherSource
import dagger.Binds
import dagger.Module
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface WidgetModule {
    // One instance, so start() launches its observer once.
    @Binds
    @Singleton
    fun bindWeatherWidgetUpdates(impl: WeatherWidgetUpdatesImpl): WeatherWidgetUpdates
}

/** What the widget and its receiver need; the system creates them, so Hilt can't inject them directly. */
@EntryPoint
@InstallIn(SingletonComponent::class)
internal interface WidgetEntryPoint {
    fun weatherSource(): WidgetWeatherSource

    fun refreshScheduler(): WidgetRefreshScheduler
}
