package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.model.units.ChosenUnits
import javax.inject.Inject

/** Changes the user's chosen units; [transform] gets the current ones, so concurrent changes don't overwrite. */
class UpdateChosenUnitsUseCase @Inject constructor(private val unitPreferencesRepository: UnitPreferencesRepository) {
    suspend operator fun invoke(transform: (ChosenUnits) -> ChosenUnits) =
        unitPreferencesRepository.updateChosenUnits(transform)
}
