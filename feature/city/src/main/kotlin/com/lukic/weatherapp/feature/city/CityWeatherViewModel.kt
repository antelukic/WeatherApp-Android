package com.lukic.weatherapp.feature.city

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukic.weatherapp.core.domain.usecase.ObserveSavedCityStatusUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitPreferencesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.RefreshWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.ToggleSavedCityUseCase
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.SavedCityStatus
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The weather of one [city] picked from search; refreshed when opened, cached like the device location's. */
@HiltViewModel(assistedFactory = CityWeatherViewModel.Factory::class)
class CityWeatherViewModel @AssistedInject constructor(
    @Assisted private val city: City,
    observeWeather: ObserveWeatherUseCase,
    private val refreshWeather: RefreshWeatherUseCase,
    observeUnitPreferences: ObserveUnitPreferencesUseCase,
    observeSavedCityStatus: ObserveSavedCityStatusUseCase,
    private val toggleSavedCity: ToggleSavedCityUseCase,
) : ViewModel() {

    private val refresh = MutableStateFlow(RefreshState())
    private var refreshJob: Job? = null

    val uiState: StateFlow<CityWeatherUiState> = combine(
        observeWeather(city.coordinates),
        observeUnitPreferences(),
        refresh,
    ) { weather, units, refresh ->
        when {
            weather != null -> CityWeatherUiState.Success(
                weather = weather.current,
                forecast = weather.forecast,
                units = units,
                isRefreshing = refresh.inProgress && refresh.userInitiated,
                refreshError = refresh.unseenError,
            )

            !refresh.inProgress && refresh.error != null -> CityWeatherUiState.LoadFailed(refresh.error)

            else -> CityWeatherUiState.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = CityWeatherUiState.Loading,
    )

    /**
     * Kept apart from [uiState]: the save button shows whatever the weather is doing. `null` until the saved
     * cities are read, so the button doesn't show a wrong state first.
     */
    val saveState: StateFlow<SavedCityStatus?> = observeSavedCityStatus(city).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = null,
    )

    init {
        // The repository skips the network while this city's cached weather is still fresh.
        refresh(userInitiated = false)
    }

    fun onAction(action: CityWeatherAction) {
        when (action) {
            // A page of home lives as long as home does; this keeps its weather current between visits.
            CityWeatherAction.Resume -> if (refreshJob?.isActive != true) refresh(userInitiated = false)

            CityWeatherAction.Refresh -> refresh(userInitiated = true)

            CityWeatherAction.DismissRefreshError -> refresh.update { it.copy(unseenError = null) }

            CityWeatherAction.ToggleSaved -> viewModelScope.launch { toggleSavedCity(city) }
        }
    }

    private fun refresh(userInitiated: Boolean) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            refresh.update { it.copy(inProgress = true, userInitiated = userInitiated, error = null) }
            val error = (refreshWeather(city.coordinates, force = userInitiated) as? DataResult.Failure)?.error
            refresh.update { RefreshState(error = error, unseenError = error ?: it.unseenError) }
        }
    }

    private data class RefreshState(
        val inProgress: Boolean = false,
        /** Whether the running refresh was started by the user (pull to refresh, retry). */
        val userInitiated: Boolean = false,
        /** The last refresh's error. */
        val error: NetworkError? = null,
        /** An error not yet shown to the user. */
        val unseenError: NetworkError? = null,
    )

    @AssistedFactory
    interface Factory {
        fun create(city: City): CityWeatherViewModel
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
