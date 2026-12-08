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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukic.weatherapp.core.designsystem.component.MessageState
import com.lukic.weatherapp.core.designsystem.component.MessageStateButton
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.result.LocationError
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.feature.home.component.CurrentConditionsCard
import com.lukic.weatherapp.feature.home.component.DailyForecastCard
import com.lukic.weatherapp.feature.home.component.HourlyForecastCard
import com.lukic.weatherapp.feature.home.component.LocationHeader
import com.lukic.weatherapp.feature.home.component.SectionTitle
import com.lukic.weatherapp.feature.home.component.WeatherDetail
import com.lukic.weatherapp.feature.home.component.WeatherDetailTile
import com.lukic.weatherapp.feature.home.component.weatherDetails

@Composable
internal fun HomeRoute(modifier: Modifier = Modifier, viewModel: HomeViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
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
        onRequestPermission = { permissionLauncher.launch(LOCATION_PERMISSION) },
        onOpenAppSettings = { context.startActivitySafely(context.appDetailsSettingsIntent()) },
        onOpenLocationSettings = { context.startActivitySafely(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
        onRefresh = { viewModel.onAction(HomeAction.Refresh) },
        onRetry = { viewModel.onAction(HomeAction.Retry) },
        onMessageDismiss = { viewModel.onAction(HomeAction.DismissMessage) },
        modifier = modifier,
    )
}

@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    onRequestPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onOpenLocationSettings: () -> Unit,
    onRefresh: () -> Unit,
    onRetry: () -> Unit,
    onMessageDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val message = (uiState as? HomeUiState.Success)?.message
    val messageText = message?.let { messageText(it) }
    val currentOnMessageDismiss by rememberUpdatedState(onMessageDismiss)
    LaunchedEffect(message) {
        if (messageText != null) {
            snackbarHostState.showSnackbar(messageText)
            currentOnMessageDismiss()
        }
    }

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
        when (uiState) {
            HomeUiState.Loading -> LoadingContent(contentModifier)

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

            is HomeUiState.LoadFailed -> LoadFailedContent(
                error = uiState.error,
                onRetry = onRetry,
                modifier = contentModifier,
            )

            is HomeUiState.Success -> WeatherContent(
                state = uiState,
                onRefresh = onRefresh,
                contentPadding = innerPadding,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class) // LoadingIndicator
@Composable
private fun LoadingContent(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.home_loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        LoadingIndicator(modifier = Modifier.semantics { contentDescription = description })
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
            MessageStateButton(stringResource(R.string.home_retry), onRetry)
        }
    }
}

@Composable
private fun LoadFailedContent(error: NetworkError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val offline = error == NetworkError.NoInternet || error == NetworkError.Timeout
    MessageState(
        icon = WeatherIcons.Offline,
        title = stringResource(if (offline) R.string.home_error_offline_title else R.string.home_error_generic_title),
        body = stringResource(if (offline) R.string.home_error_offline_body else R.string.home_error_generic_body),
        modifier = modifier,
    ) {
        MessageStateButton(stringResource(R.string.home_retry), onRetry)
    }
}

@OptIn(ExperimentalMaterial3Api::class) // PullToRefreshBox
@Composable
private fun WeatherContent(
    state: HomeUiState.Success,
    onRefresh: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val details = weatherDetails(state.weather, state.units)
    val dimensions = WeatherTheme.dimensions
    PullToRefreshBox(
        isRefreshing = state.isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize().padding(top = contentPadding.calculateTopPadding()),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = DETAIL_TILE_MIN_WIDTH.dp),
            // Keep line lengths and the hero card readable on large screens.
            modifier = Modifier
                .fillMaxHeight()
                .widthIn(max = dimensions.maxContentWidth)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = dimensions.spacing.large,
                end = dimensions.spacing.large,
                top = dimensions.spacing.small,
                bottom = dimensions.spacing.large + contentPadding.calculateBottomPadding(),
            ),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
        ) {
            item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                LocationHeader(weather = state.weather)
            }
            item(key = "current", span = { GridItemSpan(maxLineSpan) }) {
                CurrentConditionsCard(weather = state.weather, units = state.units)
            }
            state.forecast?.let { forecast ->
                if (forecast.hourly.isNotEmpty()) {
                    item(key = "hourly_title", span = { GridItemSpan(maxLineSpan) }) {
                        SectionTitle(text = stringResource(R.string.home_forecast_hourly_title))
                    }
                    item(key = "hourly", span = { GridItemSpan(maxLineSpan) }) {
                        HourlyForecastCard(
                            hourly = forecast.hourly,
                            utcOffset = forecast.utcOffset,
                            units = state.units,
                        )
                    }
                }
                if (forecast.daily.isNotEmpty()) {
                    item(key = "daily_title", span = { GridItemSpan(maxLineSpan) }) {
                        SectionTitle(text = stringResource(R.string.home_forecast_daily_title))
                    }
                    item(key = "daily", span = { GridItemSpan(maxLineSpan) }) {
                        DailyForecastCard(daily = forecast.daily, units = state.units)
                    }
                }
            }
            item(key = "details_title", span = { GridItemSpan(maxLineSpan) }) {
                SectionTitle(text = stringResource(R.string.home_details_title))
            }
            items(details, key = WeatherDetail::key) { detail ->
                WeatherDetailTile(detail = detail)
            }
        }
    }
}

@Composable
private fun messageText(message: HomeMessage): String = when (message) {
    is HomeMessage.LocationFailed -> stringResource(R.string.home_message_location_failed)

    is HomeMessage.RefreshFailed -> when (message.error) {
        NetworkError.NoInternet, NetworkError.Timeout -> stringResource(R.string.home_message_offline)
        else -> stringResource(R.string.home_message_refresh_failed)
    }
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
private const val LOCATION_PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION

/** Narrowest a detail tile may get before the grid drops a column; specific to this screen's layout. */
private const val DETAIL_TILE_MIN_WIDTH = 160
