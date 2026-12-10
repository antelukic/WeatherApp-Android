package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.settings.NotificationSettings
import kotlinx.coroutines.flow.Flow

interface NotificationSettingsRepository {
    /** Which weather notifications the user wants; all off until turned on. */
    val notificationSettings: Flow<NotificationSettings>

    /** Replaces the settings with [transform] of the stored ones, in one atomic update. */
    suspend fun updateNotificationSettings(transform: (NotificationSettings) -> NotificationSettings)
}
