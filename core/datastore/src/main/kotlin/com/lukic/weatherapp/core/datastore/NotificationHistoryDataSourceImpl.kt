package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.DataStore
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class NotificationHistoryDataSourceImpl @Inject constructor(
    private val dataStore: DataStore<NotificationHistoryData>,
) : NotificationHistoryDataSource {

    override val announcedRain: Flow<AnnouncedRain?> =
        dataStore.dataOrDefault(NotificationHistoryData()).map { it.announcedRain() }.distinctUntilChanged()

    override suspend fun setAnnouncedRain(rain: AnnouncedRain?) {
        dataStore.updateDataOrKeep { it.withAnnouncedRain(rain) }
    }

    override val announcedSevereWeather: Flow<AnnouncedSevereWeather?> =
        dataStore.dataOrDefault(NotificationHistoryData()).map { it.announcedSevereWeather() }.distinctUntilChanged()

    override suspend fun setAnnouncedSevereWeather(severe: AnnouncedSevereWeather?) {
        dataStore.updateDataOrKeep { it.withAnnouncedSevereWeather(severe) }
    }
}
