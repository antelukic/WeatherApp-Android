package com.lukic.weatherapp.feature.settings

import com.lukic.weatherapp.core.model.settings.NotificationSettings
import com.lukic.weatherapp.core.model.settings.NotificationType
import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.core.model.units.ChosenUnits
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.units.UnitSettings

internal object SettingsPreviewData {
    /**
     * Three saved cities; the morning summary on at 7:00; theme following the phone; wind and pressure chosen,
     * temperature and distance following the device.
     */
    val uiState = SettingsUiState.Success(
        savedCityCount = 3,
        themeMode = ThemeMode.System,
        units = UnitSettings(
            chosen = ChosenUnits(speed = SpeedUnit.Knots, pressure = PressureUnit.MillimetersOfMercury),
            device = UnitPreferences.Metric,
        ),
        notifications = NotificationSettings(morningSummary = true),
        appVersion = "1.0",
    )

    val notificationAccess = NotificationAccess(locationGranted = true, notificationsEnabled = true)

    /** The app has no location access, so the notification switches are disabled. */
    val noLocationAccess = NotificationAccess(locationGranted = false, notificationsEnabled = true)

    /** Rain soon is on, but the user blocked it in the system settings. */
    val rainSoonOn = uiState.copy(notifications = uiState.notifications.copy(rainSoon = true))
    val rainSoonBlocked = notificationAccess.copy(blockedTypes = setOf(NotificationType.RainSoon))
}
