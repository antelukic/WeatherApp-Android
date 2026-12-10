package com.lukic.weatherapp.core.database.di

import android.content.Context
import androidx.room.Room
import com.lukic.weatherapp.core.database.WeatherDatabase
import com.lukic.weatherapp.core.database.dao.CurrentWeatherDao
import com.lukic.weatherapp.core.database.dao.ForecastDao
import com.lukic.weatherapp.core.database.dao.RecentCityDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): WeatherDatabase =
        Room.databaseBuilder(context, WeatherDatabase::class.java, WeatherDatabase.NAME).build()

    @Provides
    fun provideCurrentWeatherDao(database: WeatherDatabase): CurrentWeatherDao = database.currentWeatherDao()

    @Provides
    fun provideForecastDao(database: WeatherDatabase): ForecastDao = database.forecastDao()

    @Provides
    fun provideRecentCityDao(database: WeatherDatabase): RecentCityDao = database.recentCityDao()
}
