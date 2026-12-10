package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.NotificationHistoryRepository
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import javax.inject.Inject

/** Remembers the severe weather that was announced, or forgets it with `null`. */
class SetAnnouncedSevereWeatherUseCase @Inject constructor(private val repository: NotificationHistoryRepository) {
    suspend operator fun invoke(severe: AnnouncedSevereWeather?) = repository.setAnnouncedSevereWeather(severe)
}
