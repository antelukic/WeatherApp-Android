package com.lukic.weatherapp.feature.city

import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates

/** A deterministic city for previews, screenshot tests and UI tests. */
internal object CityPreviewData {
    val vienna = City(name = "Vienna", state = null, countryCode = "AT", coordinates = Coordinates(48.21, 16.37))
}
