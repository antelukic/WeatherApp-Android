package com.lukic.weatherapp.core.data.repository

import com.lukic.weatherapp.core.datastore.NotificationHistoryDataSource
import com.lukic.weatherapp.core.domain.repository.NotificationHistoryRepository
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class NotificationHistoryRepositoryImpl @Inject constructor(
    private val dataSource: NotificationHistoryDataSource,
) : NotificationHistoryRepository {

    override val announcedRain: Flow<AnnouncedRain?> = dataSource.announcedRain

    override suspend fun setAnnouncedRain(rain: AnnouncedRain?) = dataSource.setAnnouncedRain(rain)

    override val announcedSevereWeather: Flow<AnnouncedSevereWeather?> = dataSource.announcedSevereWeather

    override suspend fun setAnnouncedSevereWeather(severe: AnnouncedSevereWeather?) =
        dataSource.setAnnouncedSevereWeather(severe)
}
