package com.lukic.weatherapp.feature.search

import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.domain.usecase.ObserveCurrentWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveForecastUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitPreferencesUseCase
import com.lukic.weatherapp.core.domain.usecase.RefreshWeatherUseCase
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.EmptyResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.ui.weather.WeatherPreviewData
import com.lukic.weatherapp.feature.search.city.CityWeatherAction
import com.lukic.weatherapp.feature.search.city.CityWeatherUiState
import com.lukic.weatherapp.feature.search.city.CityWeatherViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher
class CityWeatherViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val vienna = City(name = "Beč", state = null, countryCode = "AT", coordinates = Coordinates(48.21, 16.37))
    private val repository = FakeWeatherRepository()

    // Created inside each test, after MainDispatcherRule installed the test Main dispatcher.
    private fun viewModel() = CityWeatherViewModel(
        city = vienna,
        observeCurrentWeather = ObserveCurrentWeatherUseCase(repository),
        observeForecast = ObserveForecastUseCase(repository),
        refreshWeather = RefreshWeatherUseCase(repository),
        observeUnitPreferences = ObserveUnitPreferencesUseCase(FakeUnitPreferencesRepository()),
    )

    private fun TestScope.collect(viewModel: CityWeatherViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
    }

    @Test
    fun `opening the city loads its weather and forecast`() = runTest {
        val viewModel = viewModel()
        collect(viewModel)

        val state = viewModel.uiState.value as CityWeatherUiState.Success
        assertEquals(WeatherPreviewData.weather, state.weather)
        assertEquals(WeatherPreviewData.forecast, state.forecast)
        assertEquals(listOf(vienna.coordinates to false), repository.refreshes)
    }

    @Test
    fun `failure without cached weather shows an error, and retry loads the weather`() = runTest {
        repository.refreshResult = DataResult.Failure(NetworkError.NoInternet)
        val viewModel = viewModel()
        collect(viewModel)
        assertEquals(CityWeatherUiState.LoadFailed(NetworkError.NoInternet), viewModel.uiState.value)

        repository.refreshResult = DataResult.Success(Unit)
        viewModel.onAction(CityWeatherAction.Refresh)

        assertEquals(WeatherPreviewData.weather, (viewModel.uiState.value as CityWeatherUiState.Success).weather)
        assertEquals(vienna.coordinates to true, repository.refreshes.last())
    }

    @Test
    fun `refresh failure keeps cached weather and reports the error until dismissed`() = runTest {
        val viewModel = viewModel()
        collect(viewModel)
        repository.refreshResult = DataResult.Failure(NetworkError.Server(503))

        viewModel.onAction(CityWeatherAction.Refresh)

        val state = viewModel.uiState.value as CityWeatherUiState.Success
        assertEquals(WeatherPreviewData.weather, state.weather)
        assertEquals(NetworkError.Server(503), state.refreshError)

        viewModel.onAction(CityWeatherAction.DismissRefreshError)

        assertEquals(null, (viewModel.uiState.value as CityWeatherUiState.Success).refreshError)
    }

    @Test
    fun `pull to refresh forces the network and shows the indicator while in flight`() = runTest {
        val viewModel = viewModel()
        collect(viewModel)
        val gate = CompletableDeferred<Unit>()
        repository.refreshGate = gate

        viewModel.onAction(CityWeatherAction.Refresh)
        assertEquals(true, (viewModel.uiState.value as CityWeatherUiState.Success).isRefreshing)

        gate.complete(Unit)
        assertEquals(false, (viewModel.uiState.value as CityWeatherUiState.Success).isRefreshing)
        assertEquals(vienna.coordinates to true, repository.refreshes.last())
    }
}

/** In-memory cache; [refreshResult] decides whether a refresh "downloads" the preview weather and forecast. */
private class FakeWeatherRepository : WeatherRepository {
    private val weather = MutableStateFlow<Map<String, CurrentWeather>>(emptyMap())
    private val forecasts = MutableStateFlow<Map<String, Forecast>>(emptyMap())
    var refreshResult: EmptyResult<NetworkError> = DataResult.Success(Unit)
    val refreshes = mutableListOf<Pair<Coordinates, Boolean>>()

    /** When set, refreshes suspend until it is completed, to observe in-flight states. */
    var refreshGate: CompletableDeferred<Unit>? = null

    override fun observeCurrentWeather(coordinates: Coordinates): Flow<CurrentWeather?> =
        weather.map { it[coordinates.cacheKey] }

    override fun observeForecast(coordinates: Coordinates): Flow<Forecast?> = forecasts.map { it[coordinates.cacheKey] }

    override suspend fun refreshWeather(coordinates: Coordinates, force: Boolean): EmptyResult<NetworkError> {
        refreshes += coordinates to force
        refreshGate?.await()
        if (refreshResult is DataResult.Success) {
            weather.value += coordinates.cacheKey to WeatherPreviewData.weather
            forecasts.value += coordinates.cacheKey to WeatherPreviewData.forecast
        }
        return refreshResult
    }
}

private class FakeUnitPreferencesRepository : UnitPreferencesRepository {
    override val unitPreferences: Flow<UnitPreferences> = flowOf(UnitPreferences.Metric)
}
