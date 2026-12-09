package com.lukic.weatherapp.core.model.location

/** Whether a city is saved, and whether it can be. */
data class SavedCityStatus(
    val isSaved: Boolean = false,
    /** The saved city limit is reached, so this (unsaved) city can't be saved. */
    val isLimitReached: Boolean = false,
)
