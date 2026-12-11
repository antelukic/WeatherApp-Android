package com.lukic.weatherapp.core.data.mapper

import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.network.model.NetworkCity
import java.util.Locale

/** Maps a search result, naming the city in [language] (ISO 639, e.g. "hr") when the provider has that name. */
internal fun NetworkCity.asExternalModel(language: String) = City(
    name = localName(language),
    state = state?.takeIf(String::isNotBlank),
    countryCode = country?.takeIf(String::isNotBlank),
    coordinates = Coordinates(latitude = latitude, longitude = longitude),
)

/** The place's name in [language] (ISO 639, e.g. "hr") when the provider has it, otherwise its default name. */
internal fun NetworkCity.localName(language: String): String = localNames[language]?.takeIf(String::isNotBlank) ?: name

/** The phone's language as an ISO 639 code: the language tag has the modern code ("he"), unlike Locale.language. */
internal fun deviceLanguage(): String = Locale.getDefault().toLanguageTag().substringBefore('-')
