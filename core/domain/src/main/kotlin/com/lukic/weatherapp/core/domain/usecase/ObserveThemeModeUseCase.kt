package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.ThemeRepository
import com.lukic.weatherapp.core.model.settings.ThemeMode
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

/** The app's light or dark look chosen in settings. */
class ObserveThemeModeUseCase @Inject constructor(private val themeRepository: ThemeRepository) {
    operator fun invoke(): Flow<ThemeMode> = themeRepository.themeMode
}
