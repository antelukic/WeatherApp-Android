package com.lukic.weatherapp.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitSettingsUseCase
import com.lukic.weatherapp.core.domain.usecase.UpdateChosenUnitsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeUnitSettings: ObserveUnitSettingsUseCase,
    private val updateChosenUnits: UpdateChosenUnitsUseCase,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = observeUnitSettings()
        .map<_, SettingsUiState> { SettingsUiState.Success(units = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = SettingsUiState.Loading,
        )

    fun onAction(action: SettingsAction) {
        viewModelScope.launch {
            updateChosenUnits { chosen ->
                when (action) {
                    is SettingsAction.ChooseTemperatureUnit -> chosen.copy(temperature = action.unit)
                    is SettingsAction.ChooseSpeedUnit -> chosen.copy(speed = action.unit)
                    is SettingsAction.ChooseDistanceUnit -> chosen.copy(distance = action.unit)
                    is SettingsAction.ChoosePressureUnit -> chosen.copy(pressure = action.unit)
                }
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
