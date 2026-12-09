package com.lukic.weatherapp.feature.settings.savedcities

import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates

internal object SavedCitiesPreviewData {
    val vienna = City(name = "Vienna", state = null, countryCode = "AT", coordinates = Coordinates(48.21, 16.37))
    val split =
        City(name = "Split", state = "Split-Dalmatia", countryCode = "HR", coordinates = Coordinates(43.51, 16.44))
    val zagreb = City(name = "Zagreb", state = null, countryCode = "HR", coordinates = Coordinates(45.81, 15.98))

    val success = SavedCitiesUiState.Success(cities = listOf(vienna, split, zagreb))
    val empty = SavedCitiesUiState.Success(cities = emptyList())
}
