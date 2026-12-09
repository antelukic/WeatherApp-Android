package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.domain.repository.SavedCityRepository.Companion.MAX_SAVED_CITIES
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.SavedCityStatus
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/** Whether [City] is saved, and whether the saved city limit keeps it from being saved. */
class ObserveSavedCityStatusUseCase @Inject constructor(private val savedCityRepository: SavedCityRepository) {
    operator fun invoke(city: City): Flow<SavedCityStatus> = savedCityRepository.savedCities
        .map { saved ->
            val isSaved = saved.any { it.isSamePlaceAs(city) }
            SavedCityStatus(isSaved = isSaved, isLimitReached = !isSaved && saved.size >= MAX_SAVED_CITIES)
        }
        .distinctUntilChanged()
}

/** Cities in the same ~1 km area are the same saved place (see `Coordinates.cacheKey`). */
private fun City.isSamePlaceAs(other: City) = coordinates.cacheKey == other.coordinates.cacheKey
