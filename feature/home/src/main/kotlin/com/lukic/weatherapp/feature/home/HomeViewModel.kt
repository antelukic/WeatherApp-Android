package com.lukic.weatherapp.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukic.weatherapp.core.domain.usecase.GetCurrentLocationUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveSavedCitiesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitPreferencesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.RefreshWeatherUseCase
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.LocationError
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.LocationWeather
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getCurrentLocation: GetCurrentLocationUseCase,
    private val observeWeather: ObserveWeatherUseCase,
    private val refreshWeather: RefreshWeatherUseCase,
    observeUnitPreferences: ObserveUnitPreferencesUseCase,
    observeSavedCities: ObserveSavedCitiesUseCase,
) : ViewModel() {

    private val state = MutableStateFlow(HomeViewModelState())
    private var loadJob: Job? = null

    /** The cached weather of the current location; follows the location as it changes. */
    @OptIn(ExperimentalCoroutinesApi::class) // flatMapLatest
    private val weather: Flow<LocationWeather?> = state
        .map { it.location }
        .distinctUntilChanged()
        .flatMapLatest { location ->
            if (location is LocationState.Found) observeWeather(location.coordinates) else flowOf(null)
        }

    val uiState: StateFlow<HomeUiState> = combine(state, weather, observeUnitPreferences()) { state, weather, units ->
        state.toUiState(weather, units)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = HomeUiState.Loading,
    )

    /**
     * The saved cities shown as pages after the current location, oldest first; `null` until they are read, so
     * the pager isn't built with too few pages (which would lose the page restored after process death).
     */
    val savedCities: StateFlow<List<City>?> = observeSavedCities().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = null,
    )

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.PermissionStatusChanged -> onPermissionStatusChanged(action.status)
            HomeAction.Refresh -> load(userInitiated = true)
            HomeAction.Retry -> retry()
            HomeAction.DismissMessage -> state.update { it.copy(message = null) }
        }
    }

    /**
     * When granted, the weather is (re)loaded; the repository skips the network while the cached data
     * is fresh.
     */
    private fun onPermissionStatusChanged(status: LocationPermissionStatus) {
        state.update { current ->
            // A plain "not granted" check must not hide that the system dialog is no longer available.
            val keepPermanentDenial = status == LocationPermissionStatus.Denied &&
                current.permission == LocationPermissionStatus.PermanentlyDenied
            current.copy(permission = if (keepPermanentDenial) current.permission else status)
        }
        if (status == LocationPermissionStatus.Granted && loadJob?.isActive != true) load(userInitiated = false)
    }

    private fun retry() {
        state.update { it.copy(location = it.location as? LocationState.Found ?: LocationState.Idle) }
        load(userInitiated = true)
    }

    private fun load(userInitiated: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            val previous = state.value.location
            state.update {
                it.copy(
                    location = previous as? LocationState.Found ?: LocationState.Locating,
                    isFetching = true,
                    isUserInitiatedFetch = userInitiated,
                    fetchError = null,
                )
            }

            val coordinates = when (val result = getCurrentLocation()) {
                is DataResult.Success -> result.data

                is DataResult.Failure -> {
                    // Keep showing the last known location's weather if we have it.
                    if (previous is LocationState.Found) {
                        state.update { it.copy(message = HomeMessage.LocationFailed(result.error)) }
                        previous.coordinates
                    } else {
                        state.update {
                            it.copy(
                                location = LocationState.Failed(result.error),
                                isFetching = false,
                                isUserInitiatedFetch = false,
                            )
                        }
                        return@launch
                    }
                }
            }
            state.update { it.copy(location = LocationState.Found(coordinates)) }

            val error = (refreshWeather(coordinates, force = userInitiated) as? DataResult.Failure)?.error
            state.update {
                it.copy(
                    isFetching = false,
                    isUserInitiatedFetch = false,
                    fetchError = error,
                    message = error?.let(HomeMessage::RefreshFailed) ?: it.message,
                )
            }
        }
    }

    private fun HomeViewModelState.toUiState(weather: LocationWeather?, units: UnitPreferences): HomeUiState =
        when (permission) {
            null -> HomeUiState.Loading

            LocationPermissionStatus.Denied -> HomeUiState.PermissionRequired(permanentlyDenied = false)

            LocationPermissionStatus.PermanentlyDenied -> HomeUiState.PermissionRequired(permanentlyDenied = true)

            LocationPermissionStatus.Granted -> when {
                weather != null -> HomeUiState.Success(
                    weather = weather.current,
                    forecast = weather.forecast,
                    units = units,
                    isRefreshing = isFetching && isUserInitiatedFetch,
                    message = message,
                )

                location is LocationState.Failed -> when (location.error) {
                    LocationError.PermissionDenied -> HomeUiState.PermissionRequired(permanentlyDenied = false)
                    else -> HomeUiState.LocationUnavailable(location.error)
                }

                !isFetching && fetchError != null -> HomeUiState.LoadFailed(fetchError)

                else -> HomeUiState.Loading
            }
        }

    /** Everything the screen state is derived from, apart from the observed weather and units. */
    private data class HomeViewModelState(
        /** `null` until the UI has reported the permission state. */
        val permission: LocationPermissionStatus? = null,
        val location: LocationState = LocationState.Idle,
        val isFetching: Boolean = false,
        /** Whether the running fetch was started by the user (pull to refresh, retry). */
        val isUserInitiatedFetch: Boolean = false,
        val fetchError: NetworkError? = null,
        val message: HomeMessage? = null,
    )

    private sealed interface LocationState {
        data object Idle : LocationState

        data object Locating : LocationState

        data class Found(val coordinates: Coordinates) : LocationState

        data class Failed(val error: LocationError) : LocationState
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
