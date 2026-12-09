package com.lukic.weatherapp.core.datastore

import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import kotlinx.serialization.Serializable

/** The stored list of saved cities, oldest first. */
@Serializable
internal data class SavedCitiesData(val cities: List<SavedCityData> = emptyList())

@Serializable
internal data class SavedCityData(
    val name: String,
    val state: String? = null,
    val countryCode: String? = null,
    val latitude: Double,
    val longitude: Double,
)

internal fun SavedCityData.asExternalModel() = City(
    name = name,
    state = state,
    countryCode = countryCode,
    coordinates = Coordinates(latitude = latitude, longitude = longitude),
)

internal fun City.asData() = SavedCityData(
    name = name,
    state = state,
    countryCode = countryCode,
    latitude = coordinates.latitude,
    longitude = coordinates.longitude,
)

/** Stores [SavedCitiesData] as JSON. */
internal val SavedCitiesSerializer = JsonSerializer(SavedCitiesData.serializer(), defaultValue = SavedCitiesData())
