package com.lukic.weatherapp.feature.search

import androidx.lifecycle.SavedStateHandle
import com.lukic.weatherapp.core.domain.repository.CityRepository
import com.lukic.weatherapp.core.domain.usecase.AddRecentCityUseCase
import com.lukic.weatherapp.core.domain.usecase.ClearRecentCitiesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveRecentCitiesUseCase
import com.lukic.weatherapp.core.domain.usecase.RemoveRecentCityUseCase
import com.lukic.weatherapp.core.domain.usecase.SearchCitiesUseCase
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class) // test dispatcher and virtual time
class SearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val repository = FakeCityRepository()
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setUp() {
        viewModel = SearchViewModel(
            searchCities = SearchCitiesUseCase(repository),
            observeRecentCities = ObserveRecentCitiesUseCase(repository),
            addRecentCity = AddRecentCityUseCase(repository),
            removeRecentCity = RemoveRecentCityUseCase(repository),
            clearRecentCities = ClearRecentCitiesUseCase(repository),
            savedStateHandle = SavedStateHandle(),
        )
    }

    /** uiState is shared WhileSubscribed, so keep a collector active for each test. */
    private fun TestScope.collectUiState() {
        backgroundScope.launch { viewModel.uiState.collect() }
        runCurrent()
    }

    private fun TestScope.type(query: String) {
        viewModel.onAction(SearchAction.QueryChange(query))
        runCurrent()
    }

    @Test
    fun `a query shorter than two characters does not search`() = runTest {
        collectUiState()

        type("V")
        advanceTimeBy(1_000)

        assertEquals(SearchResults.Idle, viewModel.uiState.value.results)
        assertEquals(emptyList<String>(), repository.queries)
    }

    @Test
    fun `search waits for a 300 ms pause in typing`() = runTest {
        collectUiState()

        type("Vienna")
        advanceTimeBy(299)
        runCurrent()
        assertEquals(emptyList<String>(), repository.queries)

        advanceTimeBy(2)
        runCurrent()
        assertEquals(listOf("Vienna"), repository.queries)
        assertEquals(SearchResults.Found(listOf(VIENNA)), viewModel.uiState.value.results)
    }

    @Test
    fun `only the latest query is searched while typing`() = runTest {
        collectUiState()

        type("Vi")
        advanceTimeBy(200)
        type("Vie")
        advanceTimeBy(200)
        type(" Vienna ")
        advanceTimeBy(301)
        runCurrent()

        assertEquals(listOf("Vienna"), repository.queries)
    }

    @Test
    fun `clearing the query goes back to idle immediately`() = runTest {
        collectUiState()
        type("Vienna")
        advanceTimeBy(301)
        runCurrent()

        type("")

        assertEquals(SearchResults.Idle, viewModel.uiState.value.results)
    }

    @Test
    fun `no matches and failures are reported, and retry searches again`() = runTest {
        collectUiState()
        repository.result = DataResult.Success(emptyList())
        type("zzqqxx")
        advanceTimeBy(301)
        runCurrent()
        assertEquals(SearchResults.NoMatches, viewModel.uiState.value.results)

        repository.result = DataResult.Failure(NetworkError.NoInternet)
        type("Vienna")
        advanceTimeBy(301)
        runCurrent()
        assertEquals(SearchResults.Failed(NetworkError.NoInternet), viewModel.uiState.value.results)

        repository.result = DataResult.Success(listOf(VIENNA))
        viewModel.onAction(SearchAction.Retry)
        advanceTimeBy(301)
        runCurrent()
        assertEquals(SearchResults.Found(listOf(VIENNA)), viewModel.uiState.value.results)
        assertEquals(listOf("zzqqxx", "Vienna", "Vienna"), repository.queries)
    }

    @Test
    fun `picked cities become recent and can be removed or cleared`() = runTest {
        collectUiState()

        viewModel.onAction(SearchAction.CityPick(VIENNA))
        viewModel.onAction(SearchAction.CityPick(SPLIT))
        runCurrent()
        assertEquals(listOf(SPLIT, VIENNA), viewModel.uiState.value.recentCities)

        viewModel.onAction(SearchAction.RecentCityRemove(SPLIT))
        runCurrent()
        assertEquals(listOf(VIENNA), viewModel.uiState.value.recentCities)

        viewModel.onAction(SearchAction.RecentCitiesClear)
        runCurrent()
        assertEquals(emptyList<City>(), viewModel.uiState.value.recentCities)
    }
}

private val VIENNA = City(name = "Vienna", state = null, countryCode = "AT", coordinates = Coordinates(48.21, 16.37))
private val SPLIT = City(name = "Split", state = null, countryCode = "HR", coordinates = Coordinates(43.51, 16.44))

/** In-memory stand-in: returns [result] for every search and keeps recents newest first. */
private class FakeCityRepository : CityRepository {
    val queries = mutableListOf<String>()
    var result: DataResult<List<City>, NetworkError> = DataResult.Success(listOf(VIENNA))
    override val recentCities = MutableStateFlow<List<City>>(emptyList())

    override suspend fun searchCities(query: String): DataResult<List<City>, NetworkError> {
        queries += query
        return result
    }

    override suspend fun addRecentCity(city: City) {
        recentCities.value = listOf(city) + (recentCities.value - city)
    }

    override suspend fun removeRecentCity(city: City) {
        recentCities.value -= city
    }

    override suspend fun clearRecentCities() {
        recentCities.value = emptyList()
    }
}
