package com.lukic.weatherapp.feature.home

import com.lukic.weatherapp.core.domain.usecase.GetCurrentLocationUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveSavedCitiesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitPreferencesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.RefreshWeatherUseCase
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.LocationError
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.testing.FakeSavedCityRepository
import com.lukic.weatherapp.core.testing.MainDispatcherRule
import com.lukic.weatherapp.core.ui.weather.WeatherPreviewData
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val locationRepository = FakeLocationRepository()
    private val weatherRepository = FakeWeatherRepository()
    private val savedCityRepository = FakeSavedCityRepository()
    private lateinit var viewModel: HomeViewModel

    // Created after MainDispatcherRule has installed the test Main dispatcher, which viewModelScope captures.
    @Before
    fun setUp() {
        viewModel = HomeViewModel(
            getCurrentLocation = GetCurrentLocationUseCase(locationRepository),
            observeWeather = ObserveWeatherUseCase(weatherRepository),
            refreshWeather = RefreshWeatherUseCase(weatherRepository),
            observeUnitPreferences = ObserveUnitPreferencesUseCase(FakeUnitPreferencesRepository()),
            observeSavedCities = ObserveSavedCitiesUseCase(savedCityRepository),
        )
    }

    /** uiState is shared WhileSubscribed, so keep a collector active for each test. */
    private fun TestScope.collectUiState() {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }
    }

    @Test
    fun `saved cities are exposed for the pages after the current location`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.savedCities.collect() }

        savedCityRepository.savedCities.value = HomePreviewData.savedCities

        assertEquals(HomePreviewData.savedCities, viewModel.savedCities.value)
    }

    @Test
    fun `state is loading until the permission is known`() = runTest {
        collectUiState()

        assertEquals(HomeUiState.Loading, viewModel.uiState.value)
    }

    @Test
    fun `denied permission asks for access`() = runTest {
        collectUiState()

        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Denied))

        assertEquals(HomeUiState.PermissionRequired(permanentlyDenied = false), viewModel.uiState.value)
        assertEquals(0, locationRepository.calls)
    }

    @Test
    fun `permanent denial is not downgraded by a later plain denial`() = runTest {
        collectUiState()

        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.PermanentlyDenied))
        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Denied))

        assertEquals(HomeUiState.PermissionRequired(permanentlyDenied = true), viewModel.uiState.value)
    }

    @Test
    fun `granted permission loads the weather for the current location`() = runTest {
        collectUiState()

        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Granted))

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(WeatherPreviewData.weather, state.weather)
        assertEquals(WeatherPreviewData.forecast, state.forecast)
        assertEquals(false, state.isRefreshing)
        assertEquals(listOf(Coordinates(43.51, 16.44) to false), weatherRepository.refreshes)
    }

    @Test
    fun `weather without a cached forecast is shown without the forecast`() = runTest {
        collectUiState()
        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Granted))

        weatherRepository.forecastCache.value = emptyMap()

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(WeatherPreviewData.weather, state.weather)
        assertEquals(null, state.forecast)
    }

    @Test
    fun `disabled location services are reported`() = runTest {
        collectUiState()
        locationRepository.result = DataResult.Failure(LocationError.ServicesDisabled)

        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Granted))

        assertEquals(HomeUiState.LocationUnavailable(LocationError.ServicesDisabled), viewModel.uiState.value)
    }

    @Test
    fun `revoked permission during lookup asks for access again`() = runTest {
        collectUiState()
        locationRepository.result = DataResult.Failure(LocationError.PermissionDenied)

        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Granted))

        assertEquals(HomeUiState.PermissionRequired(permanentlyDenied = false), viewModel.uiState.value)
    }

    @Test
    fun `network failure without cached data shows an error`() = runTest {
        collectUiState()
        weatherRepository.refreshResult = DataResult.Failure(NetworkError.NoInternet)

        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Granted))

        assertEquals(HomeUiState.LoadFailed(NetworkError.NoInternet), viewModel.uiState.value)
    }

    @Test
    fun `retry after a failure loads the weather`() = runTest {
        collectUiState()
        weatherRepository.refreshResult = DataResult.Failure(NetworkError.Timeout)
        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Granted))

        weatherRepository.refreshResult = DataResult.Success(Unit)
        viewModel.onAction(HomeAction.Retry)

        assertTrue(viewModel.uiState.value is HomeUiState.Success)
        assertEquals(true, weatherRepository.refreshes.last().second)
    }

    @Test
    fun `refresh failure keeps cached weather and surfaces a message`() = runTest {
        collectUiState()
        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Granted))
        weatherRepository.refreshResult = DataResult.Failure(NetworkError.NoInternet)

        viewModel.onAction(HomeAction.Refresh)

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(WeatherPreviewData.weather, state.weather)
        assertEquals(HomeMessage.RefreshFailed(NetworkError.NoInternet), state.message)

        viewModel.onAction(HomeAction.DismissMessage)

        assertEquals(null, (viewModel.uiState.value as HomeUiState.Success).message)
    }

    @Test
    fun `location failure on refresh keeps the last known place`() = runTest {
        collectUiState()
        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Granted))
        locationRepository.result = DataResult.Failure(LocationError.Unavailable)

        viewModel.onAction(HomeAction.Refresh)

        val state = viewModel.uiState.value as HomeUiState.Success
        assertEquals(HomeMessage.LocationFailed(LocationError.Unavailable), state.message)
        assertEquals(Coordinates(43.51, 16.44) to true, weatherRepository.refreshes.last())
    }

    @Test
    fun `pull to refresh forces the network and shows the indicator while in flight`() = runTest {
        collectUiState()
        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Granted))
        val gate = CompletableDeferred<Unit>()
        weatherRepository.refreshGate = gate

        viewModel.onAction(HomeAction.Refresh)
        assertEquals(true, (viewModel.uiState.value as HomeUiState.Success).isRefreshing)

        gate.complete(Unit)
        assertEquals(false, (viewModel.uiState.value as HomeUiState.Success).isRefreshing)
        assertEquals(true, weatherRepository.refreshes.last().second)
    }

    @Test
    fun `resume refresh does not show the pull to refresh indicator`() = runTest {
        collectUiState()
        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Granted))
        weatherRepository.refreshGate = CompletableDeferred()

        viewModel.onAction(HomeAction.PermissionStatusChanged(LocationPermissionStatus.Granted))

        assertEquals(false, (viewModel.uiState.value as HomeUiState.Success).isRefreshing)
        assertEquals(false, weatherRepository.refreshes.last().second)
    }
}
