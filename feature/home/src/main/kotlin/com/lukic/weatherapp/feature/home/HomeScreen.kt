package com.lukic.weatherapp.feature.home

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.ViewModelStoreProvider
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import com.lukic.weatherapp.core.designsystem.component.MessageState
import com.lukic.weatherapp.core.designsystem.component.MessageStateButton
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.result.LocationError
import com.lukic.weatherapp.core.ui.R as CoreUiR
import com.lukic.weatherapp.core.ui.weather.WeatherContent
import com.lukic.weatherapp.core.ui.weather.WeatherLoadFailed
import com.lukic.weatherapp.core.ui.weather.WeatherLoading
import com.lukic.weatherapp.core.ui.weather.placeLabel
import com.lukic.weatherapp.core.ui.weather.refreshFailedMessage
import com.lukic.weatherapp.feature.city.CityWeatherPage

@Composable
internal fun HomeRoute(
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedCities by viewModel.savedCities.collectAsStateWithLifecycle()
    val savedCityViewModels = rememberSavedCityViewModels(savedCities)
    val context = LocalContext.current
    val activity = LocalActivity.current

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        // After a denial, the system dialog can only be shown again while a rationale is allowed.
        val canAskAgain = activity != null &&
            ActivityCompat.shouldShowRequestPermissionRationale(activity, LOCATION_PERMISSION)
        val status = when {
            granted -> LocationPermissionStatus.Granted
            canAskAgain -> LocationPermissionStatus.Denied
            else -> LocationPermissionStatus.PermanentlyDenied
        }
        viewModel.onAction(HomeAction.PermissionStatusChanged(status))
    }

    // Re-check on every resume: the user may have changed the permission or location settings.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val status =
            if (context.hasLocationPermission()) LocationPermissionStatus.Granted else LocationPermissionStatus.Denied
        viewModel.onAction(HomeAction.PermissionStatusChanged(status))
    }

    HomeScreen(
        uiState = uiState,
        savedCities = savedCities,
        savedCityPage = { city, contentPadding, headerScroll ->
            val owner = rememberViewModelStoreOwner(key = city.coordinates.cacheKey, provider = savedCityViewModels)
            CompositionLocalProvider(LocalViewModelStoreOwner provides owner) {
                CityWeatherPage(city = city, contentPadding = contentPadding, headerScroll = headerScroll)
            }
        },
        onRequestPermission = { permissionLauncher.launch(LOCATION_PERMISSION) },
        onOpenAppSettings = { context.startActivitySafely(context.appDetailsSettingsIntent()) },
        onOpenLocationSettings = { context.startActivitySafely(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
        onRefresh = { viewModel.onAction(HomeAction.Refresh) },
        onRetry = { viewModel.onAction(HomeAction.Retry) },
        onMessageDismiss = { viewModel.onAction(HomeAction.DismissMessage) },
        onSearchClick = onSearchClick,
        onSettingsClick = onSettingsClick,
        modifier = modifier,
    )
}

/**
 * The current location's weather, followed by one page per saved city ([savedCityPage]); swiped horizontally.
 * Until [savedCities] are read (`null`), only the current location is shown. A page's weather list collapses the
 * header as it scrolls up through the `headerScroll` connection it is given.
 */
@OptIn(ExperimentalMaterial3Api::class) // TopAppBarDefaults
@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    savedCities: List<City>?,
    savedCityPage: @Composable (
        city: City,
        contentPadding: PaddingValues,
        headerScroll: NestedScrollConnection,
    ) -> Unit,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onMessageDismiss: () -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    // Created once the saved cities are known: a pager restored with too few pages would drop its restored page.
    val pagerState = savedCities?.let { cities -> rememberPagerState(pageCount = { 1 + cities.size }) }
    val message = (uiState as? HomeUiState.Success)?.message
    val messageText = message?.let { messageText(it) }
    val currentOnMessageDismiss by rememberUpdatedState(onMessageDismiss)
    LaunchedEffect(message) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            currentOnMessageDismiss()
        }
    }

    // Settles fully expanded or collapsed after every scroll and fling.
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val currentPage = pagerState?.currentPage ?: 0
    Scaffold(
        modifier = modifier,
        // Search is available in every state, also before location access is granted.
        topBar = {
            val city = savedCities?.getOrNull(currentPage - 1)
            HomeHeader(
                title = if (city != null) {
                    placeLabel(city.name, city.countryCode)
                } else {
                    currentLocationTitle(uiState)
                },
                isCurrentLocation = city == null,
                pageCount = pagerState?.pageCount ?: 1,
                currentPage = currentPage,
                pagePosition = { pagerState?.let { it.currentPage + it.currentPageOffsetFraction } ?: 0f },
                scrollBehavior = scrollBehavior,
                onSearchClick = onSearchClick,
                onSettingsClick = onSettingsClick,
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val currentLocationPage = @Composable {
            CurrentLocationPage(
                uiState = uiState,
                contentPadding = innerPadding,
                headerScroll = scrollBehavior.nestedScrollConnection,
                onRequestPermission = onRequestPermission,
                onOpenAppSettings = onOpenAppSettings,
                onOpenLocationSettings = onOpenLocationSettings,
                onRefresh = onRefresh,
                onRetry = onRetry,
            )
        }
        if (pagerState == null) {
            currentLocationPage()
        } else {
            HorizontalPager(
                state = pagerState,
                // Keyed by place, so a removed city doesn't hand its state to the next page. The pager can still
                // ask for a page that was just removed (it adopts a new page count a frame later), hence getOrNull.
                key = { page ->
                    if (page == 0) {
                        CURRENT_LOCATION_PAGE
                    } else {
                        savedCities.getOrNull(page - 1)?.coordinates?.cacheKey ?: "$REMOVED_PAGE$page"
                    }
                },
            ) { page ->
                if (page == 0) {
                    currentLocationPage()
                } else {
                    savedCities.getOrNull(page - 1)?.let { city ->
                        savedCityPage(city, innerPadding, scrollBehavior.nestedScrollConnection)
                    }
                }
            }
        }
    }
}

/**
 * Holds one ViewModelStore per saved city page. A store is kept while its city is saved (across configuration
 * changes and while other screens are on top) and cleared once the city is removed, also when it was removed
 * from another screen.
 */
@Composable
private fun rememberSavedCityViewModels(savedCities: List<City>?): ViewModelStoreProvider {
    val parent = checkNotNull(LocalViewModelStoreOwner.current) { "Home needs a ViewModelStoreOwner" }
    // Not rememberViewModelStoreProvider(): it clears every store whenever home leaves the composition, e.g. while
    // search is open, so each saved city would reload on return.
    val provider = remember(parent) { ViewModelStoreProvider(parentOwner = parent, parentKey = SAVED_CITY_PAGES) }
    // Saved with home's state, so cities removed while home isn't composed are cleared once it is again.
    var pageKeys by rememberSaveable { mutableStateOf(emptyList<String>()) }
    LaunchedEffect(provider, savedCities) {
        if (savedCities != null) {
            val keys = savedCities.map { it.coordinates.cacheKey }
            (pageKeys - keys.toSet()).forEach(provider::clearKey)
            pageKeys = keys
        }
    }
    return provider
}

/** The device location's weather, or what is needed to show it (permission, location services, connection). */
@Composable
private fun CurrentLocationPage(
    uiState: HomeUiState,
    contentPadding: PaddingValues,
    headerScroll: NestedScrollConnection,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentModifier = modifier.padding(contentPadding)
    when (uiState) {
        HomeUiState.Loading -> WeatherLoading(contentModifier)

        is HomeUiState.PermissionRequired -> PermissionContent(
            permanentlyDenied = uiState.permanentlyDenied,
            onRequestPermission = onRequestPermission,
            onOpenAppSettings = onOpenAppSettings,
            modifier = contentModifier,
        )

        is HomeUiState.LocationUnavailable -> LocationUnavailableContent(
            error = uiState.error,
            onOpenLocationSettings = onOpenLocationSettings,
            onRetry = onRetry,
            modifier = contentModifier,
        )

        is HomeUiState.LoadFailed -> WeatherLoadFailed(
            error = uiState.error,
            onRetry = onRetry,
            modifier = contentModifier,
        )

        is HomeUiState.Success -> WeatherContent(
            weather = uiState.weather,
            forecast = uiState.forecast,
            units = uiState.units,
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            contentPadding = contentPadding,
            modifier = modifier,
            // The header shows the place's name.
            showLocationName = false,
            nestedScrollConnection = headerScroll,
        )
    }
}

/** The current location's name once its weather is known, a generic label before. */
@Composable
private fun currentLocationTitle(uiState: HomeUiState): String {
    val weather = (uiState as? HomeUiState.Success)?.weather
    return if (weather != null) {
        placeLabel(weather.locationName, weather.countryCode)
    } else {
        stringResource(CoreUiR.string.weather_place_unknown)
    }
}

@Composable
private fun PermissionContent(
    permanentlyDenied: Boolean,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MessageState(
        icon = WeatherIcons.MyLocation,
        title = stringResource(R.string.home_permission_title),
        body = stringResource(
            if (permanentlyDenied) R.string.home_permission_denied_body else R.string.home_permission_body,
        ),
        modifier = modifier,
    ) {
        if (permanentlyDenied) {
            MessageStateButton(stringResource(R.string.home_permission_settings_action), onOpenAppSettings)
        } else {
            MessageStateButton(stringResource(R.string.home_permission_action), onRequestPermission)
        }
    }
}

@Composable
private fun LocationUnavailableContent(
    error: LocationError,
    onOpenLocationSettings: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (error == LocationError.ServicesDisabled) {
        MessageState(
            icon = WeatherIcons.LocationDisabled,
            title = stringResource(R.string.home_location_disabled_title),
            body = stringResource(R.string.home_location_disabled_body),
            modifier = modifier,
        ) {
            MessageStateButton(stringResource(R.string.home_location_disabled_action), onOpenLocationSettings)
        }
    } else {
        MessageState(
            icon = WeatherIcons.LocationOff,
            title = stringResource(R.string.home_location_unavailable_title),
            body = stringResource(R.string.home_location_unavailable_body),
            modifier = modifier,
        ) {
            MessageStateButton(stringResource(CoreUiR.string.weather_retry), onRetry)
        }
    }
}

@Composable
private fun messageText(message: HomeMessage): String = when (message) {
    is HomeMessage.LocationFailed -> stringResource(R.string.home_message_location_failed)
    is HomeMessage.RefreshFailed -> refreshFailedMessage(message.error)
}

// Only approximate location is declared in the manifest, so it's the only permission that can be granted.
private fun Context.hasLocationPermission(): Boolean =
    ContextCompat.checkSelfPermission(this, LOCATION_PERMISSION) == PackageManager.PERMISSION_GRANTED

private fun Context.appDetailsSettingsIntent(): Intent =
    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", packageName, null))

/** Opens a system settings screen; some devices (e.g. managed or automotive) don't provide every screen. */
private fun Context.startActivitySafely(intent: Intent) {
    if (this !is Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        startActivity(intent)
    } catch (
        @Suppress("SwallowedException") e: ActivityNotFoundException,
    ) {
        Log.w(LOG_TAG, "No activity for ${intent.action}")
    }
}

private const val LOG_TAG = "HomeScreen"
private const val CURRENT_LOCATION_PAGE = "current_location"
private const val SAVED_CITY_PAGES = "saved_city_pages"
private const val REMOVED_PAGE = "removed_page_"
private const val LOCATION_PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION
