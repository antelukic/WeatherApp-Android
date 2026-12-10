package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import kotlinx.coroutines.flow.Flow

/** What the weather notifications already announced, so the same event isn't announced twice. */
interface NotificationHistoryRepository {
    /** The rain spell already announced; `null` if none is remembered. */
    val announcedRain: Flow<AnnouncedRain?>

    /** Remembers [rain], or forgets the spell with `null`. */
    suspend fun setAnnouncedRain(rain: AnnouncedRain?)

    /** The severe weather already announced; `null` if none is remembered. */
    val announcedSevereWeather: Flow<AnnouncedSevereWeather?>

    /** Remembers [severe], or forgets it with `null`. */
    suspend fun setAnnouncedSevereWeather(severe: AnnouncedSevereWeather?)
}
