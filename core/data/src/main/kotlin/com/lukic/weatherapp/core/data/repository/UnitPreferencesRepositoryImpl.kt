package com.lukic.weatherapp.core.data.repository

import com.lukic.weatherapp.core.data.units.DeviceUnitPreferencesSource
import com.lukic.weatherapp.core.datastore.UserPreferencesDataSource
import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.model.units.ChosenUnits
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.units.UnitSettings
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** The user's chosen units from settings, with the device locale's units for those not chosen. */
internal class UnitPreferencesRepositoryImpl @Inject constructor(
    deviceUnitPreferences: DeviceUnitPreferencesSource,
    private val userPreferences: UserPreferencesDataSource,
) : UnitPreferencesRepository {

    override val unitSettings: Flow<UnitSettings> =
        combine(userPreferences.chosenUnits, deviceUnitPreferences.unitPreferences) { chosen, device ->
            UnitSettings(chosen = chosen, device = device)
        }.distinctUntilChanged()

    override val unitPreferences: Flow<UnitPreferences> = unitSettings.map { it.effective }.distinctUntilChanged()

    override suspend fun updateChosenUnits(transform: (ChosenUnits) -> ChosenUnits) =
        userPreferences.updateChosenUnits(transform)
}
