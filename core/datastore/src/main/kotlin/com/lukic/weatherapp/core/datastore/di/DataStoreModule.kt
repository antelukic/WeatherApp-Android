package com.lukic.weatherapp.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
import com.lukic.weatherapp.core.datastore.LastLocationData
import com.lukic.weatherapp.core.datastore.LastLocationDataSource
import com.lukic.weatherapp.core.datastore.LastLocationDataSourceImpl
import com.lukic.weatherapp.core.datastore.LastLocationSerializer
import com.lukic.weatherapp.core.datastore.NotificationHistoryData
import com.lukic.weatherapp.core.datastore.NotificationHistoryDataSource
import com.lukic.weatherapp.core.datastore.NotificationHistoryDataSourceImpl
import com.lukic.weatherapp.core.datastore.NotificationHistorySerializer
import com.lukic.weatherapp.core.datastore.SavedCitiesData
import com.lukic.weatherapp.core.datastore.SavedCitiesDataSource
import com.lukic.weatherapp.core.datastore.SavedCitiesDataSourceImpl
import com.lukic.weatherapp.core.datastore.SavedCitiesSerializer
import com.lukic.weatherapp.core.datastore.UserPreferencesData
import com.lukic.weatherapp.core.datastore.UserPreferencesDataSource
import com.lukic.weatherapp.core.datastore.UserPreferencesDataSourceImpl
import com.lukic.weatherapp.core.datastore.UserPreferencesSerializer
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DataStoreModule {

    @Provides
    @Singleton
    fun provideSavedCitiesDataStore(@ApplicationContext context: Context): DataStore<SavedCitiesData> =
        DataStoreFactory.create(
            serializer = SavedCitiesSerializer,
            // A damaged file loses the saved cities rather than crashing the app on every start.
            corruptionHandler = ReplaceFileCorruptionHandler { SavedCitiesSerializer.defaultValue },
            // Under files/datastore/, which Auto Backup and device transfer include (only weather.db is excluded).
            produceFile = { context.dataStoreFile(SAVED_CITIES_FILE) },
        )

    @Provides
    @Singleton
    fun provideUserPreferencesDataStore(@ApplicationContext context: Context): DataStore<UserPreferencesData> =
        DataStoreFactory.create(
            serializer = UserPreferencesSerializer,
            // A damaged file resets the settings to the device's rather than crashing the app on every start.
            corruptionHandler = ReplaceFileCorruptionHandler { UserPreferencesSerializer.defaultValue },
            // Under files/datastore/, which Auto Backup and device transfer include.
            produceFile = { context.dataStoreFile(USER_PREFERENCES_FILE) },
        )

    @Provides
    @Singleton
    fun provideLastLocationDataStore(@ApplicationContext context: Context): DataStore<LastLocationData> =
        DataStoreFactory.create(
            serializer = LastLocationSerializer,
            // A damaged file forgets the position; it's saved again the next time the app gets one.
            corruptionHandler = ReplaceFileCorruptionHandler { LastLocationSerializer.defaultValue },
            // LAST_LOCATION_FILE is excluded from Auto Backup and device transfer in :app's backup rules.
            produceFile = { context.dataStoreFile(LAST_LOCATION_FILE) },
        )

    @Provides
    @Singleton
    fun provideNotificationHistoryDataStore(@ApplicationContext context: Context): DataStore<NotificationHistoryData> =
        DataStoreFactory.create(
            serializer = NotificationHistorySerializer,
            // A damaged file forgets what was announced; at worst one alert is repeated.
            corruptionHandler = ReplaceFileCorruptionHandler { NotificationHistorySerializer.defaultValue },
            // NOTIFICATION_HISTORY_FILE is excluded from Auto Backup and device transfer in :app's backup rules.
            produceFile = { context.dataStoreFile(NOTIFICATION_HISTORY_FILE) },
        )
}

@Module
@InstallIn(SingletonComponent::class)
internal interface DataStoreBindsModule {
    @Binds
    fun bindSavedCitiesDataSource(impl: SavedCitiesDataSourceImpl): SavedCitiesDataSource

    @Binds
    fun bindUserPreferencesDataSource(impl: UserPreferencesDataSourceImpl): UserPreferencesDataSource

    @Binds
    fun bindLastLocationDataSource(impl: LastLocationDataSourceImpl): LastLocationDataSource

    @Binds
    fun bindNotificationHistoryDataSource(impl: NotificationHistoryDataSourceImpl): NotificationHistoryDataSource
}

// File names under files/datastore/. Changing one loses what's stored in it.

private const val SAVED_CITIES_FILE = "saved_cities.json"

private const val USER_PREFERENCES_FILE = "user_preferences.json"

/** Location data, so it stays on the device: `files/datastore/last_location.json`. */
private const val LAST_LOCATION_FILE = "last_location.json"

/** Follows the device position, so it stays on the device too: `files/datastore/notification_history.json`. */
private const val NOTIFICATION_HISTORY_FILE = "notification_history.json"
