package com.lukic.weatherapp.core.data.repository

import com.lukic.weatherapp.core.datastore.NotificationHistoryDataSource
import com.lukic.weatherapp.core.domain.repository.NotificationHistoryRepository
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class NotificationHistoryRepositoryImpl @Inject constructor(
    private val dataSource: NotificationHistoryDataSource,
) : NotificationHistoryRepository {

    override val announcedRain: Flow<AnnouncedRain?> = dataSource.announcedRain

    override suspend fun setAnnouncedRain(rain: AnnouncedRain?) = dataSource.setAnnouncedRain(rain)
}
