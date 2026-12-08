package com.lukic.weatherapp.feature.search

import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates

/** Deterministic cities for previews, screenshot tests and UI tests. */
internal object SearchPreviewData {
    val vienna = City(name = "Vienna", state = null, countryCode = "AT", coordinates = Coordinates(48.21, 16.37))
    val viennaVirginia =
        City(name = "Vienna", state = "Virginia", countryCode = "US", coordinates = Coordinates(38.90, -77.27))
    val split = City(name = "Split", state = null, countryCode = "HR", coordinates = Coordinates(43.51, 16.44))
    val zagreb = City(name = "Zagreb", state = null, countryCode = "HR", coordinates = Coordinates(45.81, 15.98))
}
