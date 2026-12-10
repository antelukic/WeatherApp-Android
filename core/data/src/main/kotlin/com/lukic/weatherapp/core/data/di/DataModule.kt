package com.lukic.weatherapp.core.data.di

import android.content.Context
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.lukic.weatherapp.core.data.repository.CityRepositoryImpl
import com.lukic.weatherapp.core.data.repository.LocationRepositoryImpl
import com.lukic.weatherapp.core.data.repository.NotificationHistoryRepositoryImpl
import com.lukic.weatherapp.core.data.repository.NotificationSettingsRepositoryImpl
import com.lukic.weatherapp.core.data.repository.SavedCityRepositoryImpl
import com.lukic.weatherapp.core.data.repository.ThemeRepositoryImpl
import com.lukic.weatherapp.core.data.repository.UnitPreferencesRepositoryImpl
import com.lukic.weatherapp.core.data.repository.WeatherRepositoryImpl
import com.lukic.weatherapp.core.data.units.DeviceUnitPreferencesSource
import com.lukic.weatherapp.core.data.units.DeviceUnitPreferencesSourceImpl
import com.lukic.weatherapp.core.domain.repository.CityRepository
import com.lukic.weatherapp.core.domain.repository.LocationRepository
import com.lukic.weatherapp.core.domain.repository.NotificationHistoryRepository
import com.lukic.weatherapp.core.domain.repository.NotificationSettingsRepository
import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.domain.repository.ThemeRepository
import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface DataBindsModule {
    @Binds
    fun bindWeatherRepository(impl: WeatherRepositoryImpl): WeatherRepository

    @Binds
    fun bindCityRepository(impl: CityRepositoryImpl): CityRepository

    @Binds
    fun bindSavedCityRepository(impl: SavedCityRepositoryImpl): SavedCityRepository

    @Binds
    fun bindLocationRepository(impl: LocationRepositoryImpl): LocationRepository

    @Binds
    fun bindUnitPreferencesRepository(impl: UnitPreferencesRepositoryImpl): UnitPreferencesRepository

    @Binds
    fun bindThemeRepository(impl: ThemeRepositoryImpl): ThemeRepository

    @Binds
    fun bindNotificationSettingsRepository(impl: NotificationSettingsRepositoryImpl): NotificationSettingsRepository

    @Binds
    fun bindNotificationHistoryRepository(impl: NotificationHistoryRepositoryImpl): NotificationHistoryRepository

    @Binds
    fun bindDeviceUnitPreferencesSource(impl: DeviceUnitPreferencesSourceImpl): DeviceUnitPreferencesSource
}

@Module
@InstallIn(SingletonComponent::class)
internal object DataModule {
    @Provides
    @Singleton
    fun provideClock(): Clock = Clock.systemUTC()

    @Provides
    @Singleton
    fun provideFusedLocationProviderClient(@ApplicationContext context: Context): FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)
}
