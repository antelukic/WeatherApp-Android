package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.settings.ThemeMode
import kotlinx.coroutines.flow.Flow

interface ThemeRepository {
    /** The app's light or dark look; [ThemeMode.System] until one is chosen. */
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)
}
