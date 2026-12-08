package com.lukic.weatherapp.feature.home

import com.lukic.weatherapp.core.model.result.LocationError
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast

sealed interface HomeUiState {
    data object Loading : HomeUiState

    /** Location access is missing; [permanentlyDenied] means the system dialog can no longer be shown. */
    data class PermissionRequired(val permanentlyDenied: Boolean) : HomeUiState

    /** The device location could not be resolved and there is nothing to show. */
    data class LocationUnavailable(val error: LocationError) : HomeUiState

    /** Fetching failed and there is no cached weather to fall back on. */
    data class LoadFailed(val error: NetworkError) : HomeUiState

    data class Success(
        val weather: CurrentWeather,
        /** `null` while no forecast is cached for the location; the forecast section is then hidden. */
        val forecast: Forecast?,
        val units: UnitPreferences,
        val isRefreshing: Boolean,
        /** A non-blocking problem to surface (e.g. in a snackbar) while showing cached data. */
        val message: HomeMessage?,
    ) : HomeUiState
}

/** Non-blocking problems shown on top of existing content. */
sealed interface HomeMessage {
    data class RefreshFailed(val error: NetworkError) : HomeMessage

    data class LocationFailed(val error: LocationError) : HomeMessage
}

/** Location permission as observed by the UI layer. */
enum class LocationPermissionStatus { Granted, Denied, PermanentlyDenied }
