package com.lukic.weatherapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukic.weatherapp.core.domain.usecase.ObserveThemeModeUseCase
import com.lukic.weatherapp.core.model.settings.ThemeMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class MainActivityViewModel @Inject constructor(observeThemeMode: ObserveThemeModeUseCase) : ViewModel() {

    /** The theme chosen in settings; `null` until it is read. */
    val themeMode: StateFlow<ThemeMode?> =
        observeThemeMode().stateIn(viewModelScope, SharingStarted.Eagerly, initialValue = null)
}
