package com.lukic.weatherapp.di

import com.lukic.weatherapp.BuildConfig
import com.lukic.weatherapp.R
import com.lukic.weatherapp.feature.settings.di.AppVersionName
import com.lukic.weatherapp.feature.settings.di.LicensesResource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/** What the About section and the licenses screen need from the app build. */
@Module
@InstallIn(SingletonComponent::class)
object AboutModule {
    @Provides
    @AppVersionName
    fun provideAppVersionName(): String = BuildConfig.VERSION_NAME

    /** Generated from the app's dependencies by the AboutLibraries plugin, for each build variant. */
    @Provides
    @LicensesResource
    fun provideLicensesResource(): Int = R.raw.aboutlibraries
}
