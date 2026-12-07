package com.lukic.weatherapp.feature.home

/** Everything the home screen can ask [HomeViewModel] to do; sent through [HomeViewModel.onAction]. */
sealed interface HomeAction {
    /** The UI (re)checked the location permission, including on every resume. */
    data class PermissionStatusChanged(val status: LocationPermissionStatus) : HomeAction

    /** Pull to refresh: always hits the network. */
    data object Refresh : HomeAction

    /** Retry from a full-screen error state. */
    data object Retry : HomeAction

    /** The current [HomeMessage] was shown and dismissed. */
    data object DismissMessage : HomeAction
}
