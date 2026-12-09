package com.lukic.weatherapp.feature.city

import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast

sealed interface CityWeatherUiState {
    data object Loading : CityWeatherUiState

    /** Fetching failed and there is no cached weather for the city. */
    data class LoadFailed(val error: NetworkError) : CityWeatherUiState

    data class Success(
        val weather: CurrentWeather,
        /** `null` while no forecast is cached for the city; the forecast section is then hidden. */
        val forecast: Forecast?,
        val units: UnitPreferences,
        val isRefreshing: Boolean,
        /** A refresh failure to show (e.g. in a snackbar) on top of the cached weather. */
        val refreshError: NetworkError?,
    ) : CityWeatherUiState
}

/** Everything the city screen can ask [CityWeatherViewModel] to do; sent through [CityWeatherViewModel.onAction]. */
sealed interface CityWeatherAction {
    /** Save the city, or remove it when it is saved. */
    data object ToggleSaved : CityWeatherAction

    /** The weather is shown again: refreshes it unless the cached weather is still fresh. */
    data object Resume : CityWeatherAction

    /** Pull to refresh or retry: always hits the network. */
    data object Refresh : CityWeatherAction

    data object DismissRefreshError : CityWeatherAction
}
