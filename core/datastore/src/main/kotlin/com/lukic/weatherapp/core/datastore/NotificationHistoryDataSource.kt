package com.lukic.weatherapp.core.datastore

import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import kotlinx.coroutines.flow.Flow

/** What the weather notifications already announced. Tied to the device position, so it isn't backed up. */
interface NotificationHistoryDataSource {
    /** The rain spell already announced; `null` if none is remembered. */
    val announcedRain: Flow<AnnouncedRain?>

    /** Remembers [rain], or forgets the spell with `null` (e.g. once it's over). */
    suspend fun setAnnouncedRain(rain: AnnouncedRain?)

    /** The severe weather already announced; `null` if none is remembered. */
    val announcedSevereWeather: Flow<AnnouncedSevereWeather?>

    /** Remembers [severe], or forgets it with `null`. */
    suspend fun setAnnouncedSevereWeather(severe: AnnouncedSevereWeather?)
}
