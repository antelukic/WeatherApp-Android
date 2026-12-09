package com.lukic.weatherapp.feature.settings.savedcities

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukic.weatherapp.core.domain.usecase.MoveSavedCityUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveSavedCitiesUseCase
import com.lukic.weatherapp.core.domain.usecase.RemoveSavedCityUseCase
import com.lukic.weatherapp.core.domain.usecase.RestoreSavedCityUseCase
import com.lukic.weatherapp.core.model.location.City
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SavedCitiesViewModel @Inject constructor(
    observeSavedCities: ObserveSavedCitiesUseCase,
    private val removeSavedCity: RemoveSavedCityUseCase,
    private val restoreSavedCity: RestoreSavedCityUseCase,
    private val moveSavedCity: MoveSavedCityUseCase,
) : ViewModel() {

    private val removed = MutableStateFlow<RemovedCity?>(null)

    val uiState: StateFlow<SavedCitiesUiState> =
        combine<_, _, SavedCitiesUiState>(observeSavedCities(), removed) { cities, removed ->
            SavedCitiesUiState.Success(cities = cities, removed = removed)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = SavedCitiesUiState.Loading,
        )

    fun onAction(action: SavedCitiesAction) {
        when (action) {
            is SavedCitiesAction.Remove -> remove(action.city)

            SavedCitiesAction.Undo -> removed.getAndUpdate { null }?.let { (city, index) ->
                viewModelScope.launch { restoreSavedCity(city, index) }
            }

            SavedCitiesAction.DismissUndo -> removed.value = null

            is SavedCitiesAction.Move -> viewModelScope.launch { moveSavedCity(action.city, action.toIndex) }
        }
    }

    private fun remove(city: City) {
        val index = (uiState.value as? SavedCitiesUiState.Success)?.cities?.indexOf(city) ?: return
        if (index == -1) return
        // Only the last removal can be undone, like the snackbar that offers it.
        removed.value = RemovedCity(city, index)
        viewModelScope.launch { removeSavedCity(city) }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
