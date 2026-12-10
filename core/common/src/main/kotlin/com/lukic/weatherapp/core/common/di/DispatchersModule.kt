package com.lukic.weatherapp.core.common.di

import com.lukic.weatherapp.core.common.Dispatcher
import com.lukic.weatherapp.core.common.WeatherDispatchers
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

@Module
@InstallIn(SingletonComponent::class)
internal object DispatchersModule {

    @Provides
    @Dispatcher(WeatherDispatchers.Default)
    fun provideDefaultDispatcher(): CoroutineDispatcher = Dispatchers.Default

    @Provides
    @Dispatcher(WeatherDispatchers.IO)
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
