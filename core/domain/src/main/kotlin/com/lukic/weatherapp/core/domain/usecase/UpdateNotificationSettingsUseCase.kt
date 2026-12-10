package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.NotificationSettingsRepository
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import javax.inject.Inject

/** Changes which weather notifications the user wants, e.g. `{ it.copy(morningSummary = true) }`. */
class UpdateNotificationSettingsUseCase @Inject constructor(
    private val notificationSettingsRepository: NotificationSettingsRepository,
) {
    suspend operator fun invoke(transform: (NotificationSettings) -> NotificationSettings) =
        notificationSettingsRepository.updateNotificationSettings(transform)
}
