package com.lukic.weatherapp.feature.city.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.feature.city.CityWeatherRoute
import kotlinx.serialization.Serializable

/** Navigation 3 key of a city's weather; holds the city itself so it survives process death. */
@Serializable
data class CityNavKey(
    val name: String,
    val state: String?,
    val countryCode: String?,
    val latitude: Double,
    val longitude: Double,
) : NavKey {
    internal fun toCity() = City(
        name = name,
        state = state,
        countryCode = countryCode,
        coordinates = Coordinates(latitude = latitude, longitude = longitude),
    )
}

fun City.toNavKey() = CityNavKey(
    name = name,
    state = state,
    countryCode = countryCode,
    latitude = coordinates.latitude,
    longitude = coordinates.longitude,
)

/** The full-screen weather of one city. */
fun EntryProviderScope<NavKey>.cityEntry(onBack: () -> Unit) {
    entry<CityNavKey> { key -> CityWeatherRoute(city = key.toCity(), onBack = dropUnlessResumed(block = onBack)) }
}
