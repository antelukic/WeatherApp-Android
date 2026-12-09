package com.lukic.weatherapp.core.datastore.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.dataStoreFile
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
            produceFile = { context.dataStoreFile("saved_cities.json") },
        )

    @Provides
    @Singleton
    fun provideUserPreferencesDataStore(@ApplicationContext context: Context): DataStore<UserPreferencesData> =
        DataStoreFactory.create(
            serializer = UserPreferencesSerializer,
            // A damaged file resets the settings to the device's rather than crashing the app on every start.
            corruptionHandler = ReplaceFileCorruptionHandler { UserPreferencesSerializer.defaultValue },
            // Under files/datastore/, which Auto Backup and device transfer include.
            produceFile = { context.dataStoreFile("user_preferences.json") },
        )
}

@Module
@InstallIn(SingletonComponent::class)
internal interface DataStoreBindsModule {
    @Binds
    fun bindSavedCitiesDataSource(impl: SavedCitiesDataSourceImpl): SavedCitiesDataSource

    @Binds
    fun bindUserPreferencesDataSource(impl: UserPreferencesDataSourceImpl): UserPreferencesDataSource
}
