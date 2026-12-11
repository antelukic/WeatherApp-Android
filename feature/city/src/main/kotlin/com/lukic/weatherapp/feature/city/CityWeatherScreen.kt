package com.lukic.weatherapp.feature.city

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.SavedCityStatus
import com.lukic.weatherapp.core.ui.transition.sharedPlaceName
import com.lukic.weatherapp.core.ui.weather.WeatherContent
import com.lukic.weatherapp.core.ui.weather.WeatherLoadFailed
import com.lukic.weatherapp.core.ui.weather.WeatherLoading
import com.lukic.weatherapp.core.ui.weather.placeLabel
import com.lukic.weatherapp.core.ui.weather.refreshFailedMessage
import com.lukic.weatherapp.core.ui.weather.updatedAtLabel

/** The full-screen weather of [city], opened from search. */
@Composable
internal fun CityWeatherRoute(
    city: City,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CityWeatherViewModel = cityWeatherViewModel(city),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onAction(CityWeatherAction.Resume) }
    CityWeatherScreen(
        city = city,
        uiState = uiState,
        saveState = saveState,
        onBack = onBack,
        onSaveToggle = { viewModel.onAction(CityWeatherAction.ToggleSaved) },
        onRefresh = { viewModel.onAction(CityWeatherAction.Refresh) },
        onRefreshErrorDismiss = { viewModel.onAction(CityWeatherAction.DismissRefreshError) },
        modifier = modifier,
    )
}

/**
 * [city]'s weather as a page of another screen (e.g. home's saved city pages): no top bar and no place name
 * (the host shows it), the save button sits in the header. [contentPadding] is the space the host screen's own
 * bars take; [headerScroll] lets the host's collapsing bar follow the weather's scrolling.
 *
 * The page's ViewModel lives in [LocalViewModelStoreOwner]; a host showing several pages should give each
 * city its own owner and clear it once the city is gone (see `rememberViewModelStoreOwner`).
 */
@Composable
fun CityWeatherPage(
    city: City,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    headerScroll: NestedScrollConnection? = null,
) {
    // Keyed by city too, so pages that share an owner still get a ViewModel each.
    val viewModel = cityWeatherViewModel(city, key = "city_weather_${city.coordinates.cacheKey}")
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val saveState by viewModel.saveState.collectAsStateWithLifecycle()
    // Also runs when the page is swiped to, as it joins the composition of a resumed screen.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.onAction(CityWeatherAction.Resume) }
    val snackbarHostState = remember { SnackbarHostState() }
    Box(modifier = modifier.fillMaxSize()) {
        CityWeatherContent(
            uiState = uiState,
            onRefresh = { viewModel.onAction(CityWeatherAction.Refresh) },
            onRefreshErrorDismiss = { viewModel.onAction(CityWeatherAction.DismissRefreshError) },
            snackbarHostState = snackbarHostState,
            contentPadding = contentPadding,
            nestedScrollConnection = headerScroll,
            headerAction = saveState?.let { state ->
                {
                    SaveCityButton(state = state, onClick = { viewModel.onAction(CityWeatherAction.ToggleSaved) })
                }
            },
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(contentPadding),
        )
    }
}

/**
 * [city]'s weather on its own screen. Its name and the time of the last update are in the top bar, which collapses
 * as the weather scrolls up.
 */
@OptIn(ExperimentalMaterial3Api::class) // TopAppBarDefaults
@Composable
internal fun CityWeatherScreen(
    city: City,
    uiState: CityWeatherUiState,
    saveState: SavedCityStatus?,
    onBack: () -> Unit,
    onSaveToggle: () -> Unit,
    onRefresh: () -> Unit,
    onRefreshErrorDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val weather = (uiState as? CityWeatherUiState.Success)?.weather
    Scaffold(
        modifier = modifier,
        topBar = {
            CityTopBar(
                // Shown from the start, so the name flying in from search has a place to land while loading.
                place = placeLabel(city.name, city.countryCode),
                updatedAt = weather?.let { updatedAtLabel(it) },
                scrollBehavior = scrollBehavior,
                onBack = onBack,
                // Flies in from the search result that opened this screen, and back when leaving it.
                nameModifier = Modifier.sharedPlaceName(city.coordinates),
                // Shown once the saved state is known, so it never flips right after opening.
                actions = { saveState?.let { SaveCityButton(state = it, onClick = onSaveToggle) } },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        CityWeatherContent(
            uiState = uiState,
            onRefresh = onRefresh,
            onRefreshErrorDismiss = onRefreshErrorDismiss,
            snackbarHostState = snackbarHostState,
            contentPadding = innerPadding,
            showHeader = false,
            nestedScrollConnection = scrollBehavior.nestedScrollConnection,
        )
    }
}

/**
 * The city's weather in each state; a refresh failure over cached weather shows in [snackbarHostState]. The host
 * shows the city's name. Without [showHeader] the update time and [headerAction] are left out too (the host shows
 * them).
 */
@Composable
private fun CityWeatherContent(
    uiState: CityWeatherUiState,
    onRefresh: () -> Unit,
    onRefreshErrorDismiss: () -> Unit,
    snackbarHostState: SnackbarHostState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    headerAction: (@Composable () -> Unit)? = null,
    showHeader: Boolean = true,
    nestedScrollConnection: NestedScrollConnection? = null,
) {
    val refreshError = (uiState as? CityWeatherUiState.Success)?.refreshError
    val refreshErrorText = refreshError?.let { refreshFailedMessage(it) }
    val currentOnRefreshErrorDismiss by rememberUpdatedState(onRefreshErrorDismiss)
    LaunchedEffect(refreshError) {
        if (refreshErrorText != null) {
            snackbarHostState.showSnackbar(refreshErrorText)
            currentOnRefreshErrorDismiss()
        }
    }

    when (uiState) {
        CityWeatherUiState.Loading -> WeatherLoading(modifier.padding(contentPadding))

        is CityWeatherUiState.LoadFailed ->
            WeatherLoadFailed(error = uiState.error, onRetry = onRefresh, modifier = modifier.padding(contentPadding))

        is CityWeatherUiState.Success -> WeatherContent(
            weather = uiState.weather,
            forecast = uiState.forecast,
            units = uiState.units,
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            contentPadding = contentPadding,
            modifier = modifier,
            isCurrentLocation = false,
            headerAction = headerAction,
            showLocationName = false,
            showHeader = showHeader,
            nestedScrollConnection = nestedScrollConnection,
        )
    }
}

@Composable
private fun cityWeatherViewModel(city: City, key: String? = null): CityWeatherViewModel =
    hiltViewModel<CityWeatherViewModel, CityWeatherViewModel.Factory>(
        key = key,
        creationCallback = { factory -> factory.create(city) },
    )
