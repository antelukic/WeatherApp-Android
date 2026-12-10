package com.lukic.weatherapp.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukic.weatherapp.core.domain.usecase.ObserveNotificationSettingsUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveSavedCitiesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveThemeModeUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitSettingsUseCase
import com.lukic.weatherapp.core.domain.usecase.SetThemeModeUseCase
import com.lukic.weatherapp.core.domain.usecase.UpdateChosenUnitsUseCase
import com.lukic.weatherapp.core.domain.usecase.UpdateNotificationSettingsUseCase
import com.lukic.weatherapp.core.model.settings.NotificationType
import com.lukic.weatherapp.feature.settings.di.AppVersionName
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel
@Suppress("LongParameterList")
@Inject
constructor(
    observeSavedCities: ObserveSavedCitiesUseCase,
    observeThemeMode: ObserveThemeModeUseCase,
    observeUnitSettings: ObserveUnitSettingsUseCase,
    observeNotificationSettings: ObserveNotificationSettingsUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val updateChosenUnits: UpdateChosenUnitsUseCase,
    private val updateNotificationSettings: UpdateNotificationSettingsUseCase,
    @param:AppVersionName private val appVersion: String,
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> =
        combine<_, _, _, _, SettingsUiState>(
            observeSavedCities(),
            observeThemeMode(),
            observeUnitSettings(),
            observeNotificationSettings(),
        ) { savedCities, themeMode, units, notifications ->
            SettingsUiState.Success(
                savedCityCount = savedCities.size,
                themeMode = themeMode,
                units = units,
                notifications = notifications,
                appVersion = appVersion,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = SettingsUiState.Loading,
        )

    fun onAction(action: SettingsAction) {
        viewModelScope.launch {
            when (action) {
                is SettingsAction.ChooseThemeMode -> setThemeMode(action.mode)

                is SettingsAction.ChooseTemperatureUnit -> updateChosenUnits { it.copy(temperature = action.unit) }

                is SettingsAction.ChooseSpeedUnit -> updateChosenUnits { it.copy(speed = action.unit) }

                is SettingsAction.ChooseDistanceUnit -> updateChosenUnits { it.copy(distance = action.unit) }

                is SettingsAction.ChoosePressureUnit -> updateChosenUnits { it.copy(pressure = action.unit) }

                is SettingsAction.SetNotification -> updateNotificationSettings { settings ->
                    when (action.type) {
                        NotificationType.MorningSummary -> settings.copy(morningSummary = action.enabled)
                        NotificationType.RainSoon -> settings.copy(rainSoon = action.enabled)
                        NotificationType.SevereWeather -> settings.copy(severeWeather = action.enabled)
                    }
                }

                is SettingsAction.SetMorningSummaryTime ->
                    updateNotificationSettings { it.copy(morningSummaryTime = action.time) }
            }
        }
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
