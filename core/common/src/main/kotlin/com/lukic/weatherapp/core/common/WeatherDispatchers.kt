package com.lukic.weatherapp.core.common

import javax.inject.Qualifier

/** Picks the injected `CoroutineDispatcher`, so tests can swap it for a test dispatcher. */
@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val dispatcher: WeatherDispatchers)

enum class WeatherDispatchers {
    Default,
    IO,
}
