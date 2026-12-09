package com.lukic.weatherapp.feature.settings.licenses

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class LicensesViewModel @Inject constructor(loader: LicensesLoader) : ViewModel() {

    // Read once per screen: the list is fixed at build time.
    val uiState: StateFlow<LicensesUiState> = flow { emit(LicensesUiState.Success(loader.load())) }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = LicensesUiState.Loading,
    )
}
