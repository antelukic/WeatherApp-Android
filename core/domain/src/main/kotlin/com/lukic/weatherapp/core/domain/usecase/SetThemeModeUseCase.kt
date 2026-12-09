package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.ThemeRepository
import com.lukic.weatherapp.core.model.settings.ThemeMode
import javax.inject.Inject

/** Makes the app light, dark, or follow the phone. */
class SetThemeModeUseCase @Inject constructor(private val themeRepository: ThemeRepository) {
    suspend operator fun invoke(mode: ThemeMode) = themeRepository.setThemeMode(mode)
}
