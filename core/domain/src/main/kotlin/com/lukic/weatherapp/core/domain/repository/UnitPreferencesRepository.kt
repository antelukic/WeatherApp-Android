package com.lukic.weatherapp.core.domain.repository

import com.lukic.weatherapp.core.model.units.ChosenUnits
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.units.UnitSettings
import kotlinx.coroutines.flow.Flow

interface UnitPreferencesRepository {
    /** The units to display values in: the user's chosen ones, the device's for the rest. */
    val unitPreferences: Flow<UnitPreferences>

    /** The user's chosen units next to the device's, for settings. */
    val unitSettings: Flow<UnitSettings>

    /** Replaces the chosen units with [transform] of the current ones, in one atomic update. */
    suspend fun updateChosenUnits(transform: (ChosenUnits) -> ChosenUnits)
}
