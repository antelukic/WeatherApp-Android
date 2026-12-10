package com.lukic.weatherapp.core.data.repository

import com.lukic.weatherapp.core.datastore.UserPreferencesDataSource
import com.lukic.weatherapp.core.domain.repository.NotificationSettingsRepository
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class NotificationSettingsRepositoryImpl @Inject constructor(
    private val userPreferences: UserPreferencesDataSource,
) : NotificationSettingsRepository {

    override val notificationSettings: Flow<NotificationSettings> = userPreferences.notificationSettings

    override suspend fun updateNotificationSettings(transform: (NotificationSettings) -> NotificationSettings) =
        userPreferences.updateNotificationSettings(transform)
}
