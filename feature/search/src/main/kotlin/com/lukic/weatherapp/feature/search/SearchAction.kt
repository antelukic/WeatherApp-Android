package com.lukic.weatherapp.feature.search

import com.lukic.weatherapp.core.model.location.City

/** Everything the search screen can ask [SearchViewModel] to do; sent through [SearchViewModel.onAction]. */
sealed interface SearchAction {
    data class QueryChange(val query: String) : SearchAction

    /** Search the current query again after a failure. */
    data object Retry : SearchAction

    /** The user opened [city]; it is remembered as a recent city. */
    data class CityPick(val city: City) : SearchAction

    data class RecentCityRemove(val city: City) : SearchAction

    data object RecentCitiesClear : SearchAction
}
