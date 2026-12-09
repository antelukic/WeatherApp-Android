package com.lukic.weatherapp.feature.settings.savedcities

import com.lukic.weatherapp.core.model.location.City

sealed interface SavedCitiesUiState {
    /** The saved cities aren't read yet. */
    data object Loading : SavedCitiesUiState

    /** [cities] in the order of home's pages; [removed] is the last removal that can still be undone. */
    data class Success(val cities: List<City>, val removed: RemovedCity? = null) : SavedCitiesUiState
}

/** A removed [city] and the [index] it had, to put it back there on undo. */
data class RemovedCity(val city: City, val index: Int)

/** Everything the saved cities screen can ask [SavedCitiesViewModel] to do. */
sealed interface SavedCitiesAction {
    data class Remove(val city: City) : SavedCitiesAction

    /** Puts the last removed city back. */
    data object Undo : SavedCitiesAction

    /** The last removal can no longer be undone, e.g. its snackbar timed out. */
    data object DismissUndo : SavedCitiesAction

    data class Move(val city: City, val toIndex: Int) : SavedCitiesAction
}
