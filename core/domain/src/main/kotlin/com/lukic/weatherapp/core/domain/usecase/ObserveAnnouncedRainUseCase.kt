package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.NotificationHistoryRepository
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** The rain spell the rain-soon notification already announced; `null` if none is remembered. */
class ObserveAnnouncedRainUseCase @Inject constructor(private val repository: NotificationHistoryRepository) {
    operator fun invoke(): Flow<AnnouncedRain?> = repository.announcedRain
}
