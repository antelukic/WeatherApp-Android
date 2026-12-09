package com.lukic.weatherapp.feature.settings

import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.units.UnitSettings

sealed interface SettingsUiState {
    /** The stored settings aren't read yet. */
    data object Loading : SettingsUiState

    data class Success(val themeMode: ThemeMode, val units: UnitSettings) : SettingsUiState
}

/**
 * Everything the settings screen can ask [SettingsViewModel] to do; sent through [SettingsViewModel.onAction].
 * A `null` unit goes back to the device's.
 */
sealed interface SettingsAction {
    data class ChooseThemeMode(val mode: ThemeMode) : SettingsAction

    data class ChooseTemperatureUnit(val unit: TemperatureUnit?) : SettingsAction

    data class ChooseSpeedUnit(val unit: SpeedUnit?) : SettingsAction

    data class ChooseDistanceUnit(val unit: DistanceUnit?) : SettingsAction

    data class ChoosePressureUnit(val unit: PressureUnit?) : SettingsAction
}
