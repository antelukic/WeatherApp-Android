package com.lukic.weatherapp.feature.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lukic.weatherapp.core.domain.usecase.AddRecentCityUseCase
import com.lukic.weatherapp.core.domain.usecase.ClearRecentCitiesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveRecentCitiesUseCase
import com.lukic.weatherapp.core.domain.usecase.RemoveRecentCityUseCase
import com.lukic.weatherapp.core.domain.usecase.SearchCitiesUseCase
import com.lukic.weatherapp.core.model.result.DataResult
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Duration
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchCities: SearchCitiesUseCase,
    observeRecentCities: ObserveRecentCitiesUseCase,
    private val addRecentCity: AddRecentCityUseCase,
    private val removeRecentCity: RemoveRecentCityUseCase,
    private val clearRecentCities: ClearRecentCitiesUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    /**
     * The text in the search field. Kept apart from [uiState] and updated synchronously, so the text field
     * never lags behind typing; saved so it survives process death.
     */
    val query: StateFlow<String> = savedStateHandle.getStateFlow(QUERY_KEY, "")

    /** Bumped by [SearchAction.Retry] to search the same query again. */
    private val retries = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class) // flatMapLatest
    private val results: Flow<SearchResults> = combine(query, retries) { query, _ -> query.trim() }
        .flatMapLatest { query ->
            if (query.length < MIN_QUERY_LENGTH) flowOf(SearchResults.Idle) else search(query)
        }

    val uiState: StateFlow<SearchUiState> = combine(results, observeRecentCities()) { results, recentCities ->
        SearchUiState(results = results, recentCities = recentCities)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
        initialValue = SearchUiState(),
    )

    fun onAction(action: SearchAction) {
        when (action) {
            is SearchAction.QueryChange -> savedStateHandle[QUERY_KEY] = action.query
            SearchAction.Retry -> retries.update { it + 1 }
            is SearchAction.CityPick -> viewModelScope.launch { addRecentCity(action.city) }
            is SearchAction.RecentCityRemove -> viewModelScope.launch { removeRecentCity(action.city) }
            SearchAction.RecentCitiesClear -> viewModelScope.launch { clearRecentCities() }
        }
    }

    /** Waits until typing pauses (cancelled by the next keystroke via flatMapLatest), then searches. */
    private fun search(query: String): Flow<SearchResults> = flow {
        delay(DEBOUNCE.toMillis())
        emit(SearchResults.Loading)
        val result = searchCities(query)
        emit(
            when (result) {
                is DataResult.Success ->
                    if (result.data.isEmpty()) SearchResults.NoMatches else SearchResults.Found(result.data)

                is DataResult.Failure -> SearchResults.Failed(result.error)
            },
        )
    }

    private companion object {
        const val QUERY_KEY = "query"
        const val MIN_QUERY_LENGTH = 2
        val DEBOUNCE: Duration = Duration.ofMillis(300)
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
