package com.lukic.weatherapp.core.data.mapper

import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.network.model.NetworkCity

/** Maps a search result, naming the city in [language] (ISO 639, e.g. "hr") when the provider has that name. */
internal fun NetworkCity.asExternalModel(language: String) = City(
    name = localNames[language]?.takeIf(String::isNotBlank) ?: name,
    state = state?.takeIf(String::isNotBlank),
    countryCode = country?.takeIf(String::isNotBlank),
    coordinates = Coordinates(latitude = latitude, longitude = longitude),
)
