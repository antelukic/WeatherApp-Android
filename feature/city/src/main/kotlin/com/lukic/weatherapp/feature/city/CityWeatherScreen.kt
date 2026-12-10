package com.lukic.weatherapp.feature.city

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.SavedCityStatus
import com.lukic.weatherapp.core.ui.transition.sharedPlaceName
import com.lukic.weatherapp.core.ui.weather.WeatherContent
import com.lukic.weatherapp.core.ui.weather.WeatherLoadFailed
import com.lukic.weatherapp.core.ui.weather.WeatherLoading
import com.lukic.weatherapp.core.ui.weather.WeatherPlaceHeading
import com.lukic.weatherapp.core.ui.weather.placeLabel
import com.lukic.weatherapp.core.ui.weather.refreshFailedMessage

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
            city = city,
            uiState = uiState,
            onRefresh = { viewModel.onAction(CityWeatherAction.Refresh) },
            onRefreshErrorDismiss = { viewModel.onAction(CityWeatherAction.DismissRefreshError) },
            snackbarHostState = snackbarHostState,
            contentPadding = contentPadding,
            showLocationName = false,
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

@OptIn(ExperimentalMaterial3Api::class) // TopAppBar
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
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                // The city's name is the heading of the weather content below.
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(WeatherIcons.Back),
                            contentDescription = stringResource(R.string.city_back),
                        )
                    }
                },
                // Shown once the saved state is known, so it never flips right after opening.
                actions = { saveState?.let { SaveCityButton(state = it, onClick = onSaveToggle) } },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        CityWeatherContent(
            city = city,
            uiState = uiState,
            onRefresh = onRefresh,
            onRefreshErrorDismiss = onRefreshErrorDismiss,
            snackbarHostState = snackbarHostState,
            contentPadding = innerPadding,
        )
    }
}

/** The city's weather in each state; a refresh failure over cached weather shows in [snackbarHostState]. */
@Composable
private fun CityWeatherContent(
    city: City,
    uiState: CityWeatherUiState,
    onRefresh: () -> Unit,
    onRefreshErrorDismiss: () -> Unit,
    snackbarHostState: SnackbarHostState,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    headerAction: (@Composable () -> Unit)? = null,
    showLocationName: Boolean = true,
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

    // Flies in from the search result that opened this screen, and back when leaving it.
    val nameModifier = Modifier.sharedPlaceName(city.coordinates)
    when (uiState) {
        // The name is shown from the start, so it has a place to land while the weather is loading.
        CityWeatherUiState.Loading -> if (showLocationName) {
            WeatherPlaceHeading(
                place = placeLabel(city.name, city.countryCode),
                contentPadding = contentPadding,
                modifier = modifier,
                nameModifier = nameModifier,
            ) {
                WeatherLoading(Modifier.weight(1f))
            }
        } else {
            WeatherLoading(modifier.padding(contentPadding))
        }

        is CityWeatherUiState.LoadFailed -> if (showLocationName) {
            WeatherPlaceHeading(
                place = placeLabel(city.name, city.countryCode),
                contentPadding = contentPadding,
                modifier = modifier,
                nameModifier = nameModifier,
            ) {
                WeatherLoadFailed(error = uiState.error, onRetry = onRefresh, modifier = Modifier.weight(1f))
            }
        } else {
            WeatherLoadFailed(error = uiState.error, onRetry = onRefresh, modifier = modifier.padding(contentPadding))
        }

        is CityWeatherUiState.Success -> WeatherContent(
            weather = uiState.weather,
            forecast = uiState.forecast,
            units = uiState.units,
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            contentPadding = contentPadding,
            modifier = modifier,
            locationName = city.name,
            isCurrentLocation = false,
            headerAction = headerAction,
            showLocationName = showLocationName,
            locationNameModifier = nameModifier,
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
