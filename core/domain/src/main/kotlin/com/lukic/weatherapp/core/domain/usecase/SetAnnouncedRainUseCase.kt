package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.NotificationHistoryRepository
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import javax.inject.Inject

/** Remembers the rain spell that was announced, or forgets it with `null` once it's over. */
class SetAnnouncedRainUseCase @Inject constructor(private val repository: NotificationHistoryRepository) {
    suspend operator fun invoke(rain: AnnouncedRain?) = repository.setAnnouncedRain(rain)
}
