package com.lukic.weatherapp.feature.search.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.feature.search.SearchRoute
import com.lukic.weatherapp.feature.search.city.CityWeatherRoute
import kotlinx.serialization.Serializable

/** Navigation 3 key of the city search screen. */
@Serializable
data object SearchNavKey : NavKey

/** Navigation 3 key of a searched city's weather; holds the city itself so it survives process death. */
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

/** The search screen and the weather of a city opened from it. */
fun EntryProviderScope<NavKey>.searchEntries(onBack: () -> Unit, onCityClick: (City) -> Unit) {
    entry<SearchNavKey> { SearchRoute(onBack = onBack, onCityClick = onCityClick) }
    entry<CityNavKey> { key -> CityWeatherRoute(city = key.toCity(), onBack = onBack) }
}
