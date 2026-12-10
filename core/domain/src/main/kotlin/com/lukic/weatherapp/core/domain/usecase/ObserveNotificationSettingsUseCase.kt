package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.NotificationSettingsRepository
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveNotificationSettingsUseCase @Inject constructor(
    private val notificationSettingsRepository: NotificationSettingsRepository,
) {
    operator fun invoke(): Flow<NotificationSettings> = notificationSettingsRepository.notificationSettings
}
