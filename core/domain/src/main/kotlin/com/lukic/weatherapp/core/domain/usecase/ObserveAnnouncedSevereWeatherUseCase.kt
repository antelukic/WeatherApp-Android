package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.NotificationHistoryRepository
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** The severe weather the notification already announced; `null` if none is remembered. */
class ObserveAnnouncedSevereWeatherUseCase @Inject constructor(private val repository: NotificationHistoryRepository) {
    operator fun invoke(): Flow<AnnouncedSevereWeather?> = repository.announcedSevereWeather
}
