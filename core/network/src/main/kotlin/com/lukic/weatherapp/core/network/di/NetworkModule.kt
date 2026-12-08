package com.lukic.weatherapp.core.network.di

import com.lukic.weatherapp.core.network.BuildConfig
import com.lukic.weatherapp.core.network.datasource.CityNetworkDataSource
import com.lukic.weatherapp.core.network.datasource.CityNetworkDataSourceImpl
import com.lukic.weatherapp.core.network.datasource.WeatherNetworkDataSource
import com.lukic.weatherapp.core.network.datasource.WeatherNetworkDataSourceImpl
import com.lukic.weatherapp.core.network.ktor.createHttpClient
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.serialization.json.Json

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class OpenWeatherApiKey

@Module
@InstallIn(SingletonComponent::class)
internal object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideHttpClient(json: Json): HttpClient =
        createHttpClient(engine = OkHttp.create(), json = json, enableLogging = BuildConfig.DEBUG)

    @Provides
    @OpenWeatherApiKey
    fun provideOpenWeatherApiKey(): String = BuildConfig.WEATHER_API_KEY
}

@Module
@InstallIn(SingletonComponent::class)
internal interface NetworkBindsModule {
    @Binds
    fun bindWeatherNetworkDataSource(impl: WeatherNetworkDataSourceImpl): WeatherNetworkDataSource

    @Binds
    fun bindCityNetworkDataSource(impl: CityNetworkDataSourceImpl): CityNetworkDataSource
}
