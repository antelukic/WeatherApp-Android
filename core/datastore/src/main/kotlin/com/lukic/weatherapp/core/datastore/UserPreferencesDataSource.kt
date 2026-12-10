package com.lukic.weatherapp.core.datastore

import com.lukic.weatherapp.core.model.settings.NotificationSettings
import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.core.model.units.ChosenUnits
import kotlinx.coroutines.flow.Flow

/** The user's settings, stored on the device and included in backups. */
interface UserPreferencesDataSource {
    val chosenUnits: Flow<ChosenUnits>

    /** Replaces the chosen units with [transform] of the stored ones, in one atomic update. */
    suspend fun updateChosenUnits(transform: (ChosenUnits) -> ChosenUnits)

    /** The app's light or dark look; [ThemeMode.System] until one is chosen. */
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)

    /** Which weather notifications the user wants; all off until turned on. */
    val notificationSettings: Flow<NotificationSettings>

    /** Replaces the notification settings with [transform] of the stored ones, in one atomic update. */
    suspend fun updateNotificationSettings(transform: (NotificationSettings) -> NotificationSettings)
}
