package com.lukic.weatherapp.core.common

import javax.inject.Qualifier

/**
 * The `CoroutineScope` of the whole app process, for work that follows app-wide data for as long as the process
 * lives. A failing child doesn't cancel the others.
 */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class ApplicationScope
