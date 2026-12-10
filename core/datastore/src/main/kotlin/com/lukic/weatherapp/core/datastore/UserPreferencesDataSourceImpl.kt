package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.DataStore
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.core.model.units.ChosenUnits
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

internal class UserPreferencesDataSourceImpl @Inject constructor(
    private val dataStore: DataStore<UserPreferencesData>,
) : UserPreferencesDataSource {

    private val data = dataStore.dataOrDefault(UserPreferencesData())

    override val chosenUnits: Flow<ChosenUnits> = data.map { it.chosenUnits() }.distinctUntilChanged()

    override val themeMode: Flow<ThemeMode> = data.map { it.chosenThemeMode() }.distinctUntilChanged()

    override val notificationSettings: Flow<NotificationSettings> =
        data.map { it.notificationSettings() }.distinctUntilChanged()

    override suspend fun updateChosenUnits(transform: (ChosenUnits) -> ChosenUnits) {
        dataStore.updateDataOrKeep { data -> data.withChosenUnits(transform(data.chosenUnits())) }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.updateDataOrKeep { it.withThemeMode(mode) }
    }

    override suspend fun updateNotificationSettings(transform: (NotificationSettings) -> NotificationSettings) {
        dataStore.updateDataOrKeep { data -> data.withNotificationSettings(transform(data.notificationSettings())) }
    }
}
