package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.units.UnitPreferences
import kotlinx.coroutines.flow.Flow

interface UnitPreferencesRepository {
    val unitPreferences: Flow<UnitPreferences>
}
