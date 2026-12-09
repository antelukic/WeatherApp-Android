package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.model.units.UnitSettings
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** The user's chosen units next to the device's. */
class ObserveUnitSettingsUseCase @Inject constructor(
    private val unitPreferencesRepository: UnitPreferencesRepository,
) {
    operator fun invoke(): Flow<UnitSettings> = unitPreferencesRepository.unitSettings
}
