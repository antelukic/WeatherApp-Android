package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.model.units.UnitPreferences
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveUnitPreferencesUseCase @Inject constructor(
    private val unitPreferencesRepository: UnitPreferencesRepository,
) {
    operator fun invoke(): Flow<UnitPreferences> = unitPreferencesRepository.unitPreferences
}
