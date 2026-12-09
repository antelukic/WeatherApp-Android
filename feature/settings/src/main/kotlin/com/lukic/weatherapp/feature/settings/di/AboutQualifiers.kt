package com.lukic.weatherapp.feature.settings.di

import javax.inject.Qualifier

/** The app's version name, e.g. "1.0"; provided by the app module, which owns the version. */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class AppVersionName

/**
 * The raw resource with the app's open-source libraries and their licenses; provided by the app module, where
 * the AboutLibraries plugin generates it from the app's dependencies.
 */
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class LicensesResource
