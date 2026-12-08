package com.lukic.weatherapp.feature.search

import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.result.NetworkError

/** What the search screen shows below the search field. */
data class SearchUiState(
    val results: SearchResults = SearchResults.Idle,
    /** Recently picked cities, newest first; shown while there is no query to search for. */
    val recentCities: List<City> = emptyList(),
)

sealed interface SearchResults {
    /** The query is too short to search; recent cities are shown instead. */
    data object Idle : SearchResults

    data object Loading : SearchResults

    data class Found(val cities: List<City>) : SearchResults

    data object NoMatches : SearchResults

    data class Failed(val error: NetworkError) : SearchResults
}
