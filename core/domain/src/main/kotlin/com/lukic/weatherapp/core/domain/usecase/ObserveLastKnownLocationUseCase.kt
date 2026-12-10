package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.LocationRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** The device position the app last got while open; `null` until it gets one. */
class ObserveLastKnownLocationUseCase @Inject constructor(private val locationRepository: LocationRepository) {
    operator fun invoke(): Flow<Coordinates?> = locationRepository.lastKnownLocation
}
