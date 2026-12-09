package com.lukic.weatherapp.core.data.repository

import com.lukic.weatherapp.core.datastore.UserPreferencesDataSource
import com.lukic.weatherapp.core.domain.repository.ThemeRepository
import com.lukic.weatherapp.core.model.settings.ThemeMode
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

internal class ThemeRepositoryImpl @Inject constructor(private val userPreferences: UserPreferencesDataSource) :
    ThemeRepository {

    override val themeMode: Flow<ThemeMode> = userPreferences.themeMode

    override suspend fun setThemeMode(mode: ThemeMode) = userPreferences.setThemeMode(mode)
}
