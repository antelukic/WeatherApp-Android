package com.lukic.weatherapp.feature.home

import com.lukic.weatherapp.core.domain.repository.LocationRepository
import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.EmptyResult
import com.lukic.weatherapp.core.model.result.LocationError
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.units.ChosenUnits
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.units.UnitSettings
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.ui.weather.WeatherPreviewData
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

internal class FakeLocationRepository : LocationRepository {
    var result: DataResult<Coordinates, LocationError> = DataResult.Success(Coordinates(43.51, 16.44))
    var calls = 0

    override suspend fun getCurrentLocation(): DataResult<Coordinates, LocationError> {
        calls++
        return result
    }
}

/**
 * In-memory cache; [refreshResult] decides whether a refresh "downloads" [weatherOnRefresh] and
 * [forecastOnRefresh].
 */
internal class FakeWeatherRepository : WeatherRepository {
    val cache = MutableStateFlow<Map<String, CurrentWeather>>(emptyMap())
    val forecastCache = MutableStateFlow<Map<String, Forecast>>(emptyMap())
    var refreshResult: EmptyResult<NetworkError> = DataResult.Success(Unit)
    var weatherOnRefresh: CurrentWeather = WeatherPreviewData.weather
    var forecastOnRefresh: Forecast = WeatherPreviewData.forecast
    val refreshes = mutableListOf<Pair<Coordinates, Boolean>>()

    /** When set, refreshes suspend until it is completed — to observe in-flight states. */
    var refreshGate: CompletableDeferred<Unit>? = null

    override fun observeCurrentWeather(coordinates: Coordinates): Flow<CurrentWeather?> =
        cache.map { it[coordinates.cacheKey] }

    override fun observeForecast(coordinates: Coordinates): Flow<Forecast?> =
        forecastCache.map { it[coordinates.cacheKey] }

    override suspend fun refreshWeather(coordinates: Coordinates, force: Boolean): EmptyResult<NetworkError> {
        refreshes += coordinates to force
        refreshGate?.await()
        if (refreshResult is DataResult.Success) {
            cache.value += coordinates.cacheKey to weatherOnRefresh
            forecastCache.value += coordinates.cacheKey to forecastOnRefresh
        }
        return refreshResult
    }
}

/** Saved cities set directly by tests. */
internal class FakeSavedCityRepository : SavedCityRepository {
    override val savedCities = MutableStateFlow<List<City>>(emptyList())

    override suspend fun toggleCity(city: City) {
        savedCities.value = if (city in savedCities.value) savedCities.value - city else savedCities.value + city
    }
}

internal class FakeUnitPreferencesRepository : UnitPreferencesRepository {
    override val unitPreferences = MutableStateFlow(UnitPreferences.Metric)
    override val unitSettings: Flow<UnitSettings> =
        unitPreferences.map { UnitSettings(chosen = ChosenUnits(), device = it) }

    override suspend fun updateChosenUnits(transform: (ChosenUnits) -> ChosenUnits) = Unit
}
