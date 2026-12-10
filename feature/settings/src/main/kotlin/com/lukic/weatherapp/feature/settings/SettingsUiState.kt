package com.lukic.weatherapp.feature.settings

import com.lukic.weatherapp.core.domain.repository.SavedCityRepository.Companion.MAX_SAVED_CITIES
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import com.lukic.weatherapp.core.model.settings.NotificationType
import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.units.UnitSettings
import java.time.LocalTime

sealed interface SettingsUiState {
    /** The stored settings aren't read yet. */
    data object Loading : SettingsUiState

    /** [savedCityCount] saved cities, out of at most [maxSavedCities]; [appVersion] is e.g. "1.0". */
    data class Success(
        val savedCityCount: Int,
        val themeMode: ThemeMode,
        val units: UnitSettings,
        val notifications: NotificationSettings,
        val appVersion: String,
        val maxSavedCities: Int = MAX_SAVED_CITIES,
    ) : SettingsUiState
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

    /** Turns one type of notification on or off. */
    data class SetNotification(val type: NotificationType, val enabled: Boolean) : SettingsAction

    data class SetMorningSummaryTime(val time: LocalTime) : SettingsAction
}
