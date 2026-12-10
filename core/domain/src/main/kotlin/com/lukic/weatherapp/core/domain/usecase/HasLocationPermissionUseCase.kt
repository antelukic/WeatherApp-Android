package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.LocationRepository
import javax.inject.Inject

/** Whether the app may read the device's position. */
class HasLocationPermissionUseCase @Inject constructor(private val locationRepository: LocationRepository) {
    operator fun invoke(): Boolean = locationRepository.hasLocationPermission()
}
