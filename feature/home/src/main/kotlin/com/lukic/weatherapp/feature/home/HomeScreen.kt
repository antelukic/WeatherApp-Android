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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukic.weatherapp.core.designsystem.component.MessageState
import com.lukic.weatherapp.core.designsystem.component.MessageStateButton
import com.lukic.weatherapp.core.designsystem.component.SearchBarButton
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.result.LocationError
import com.lukic.weatherapp.core.ui.R as CoreUiR
import com.lukic.weatherapp.core.ui.weather.WeatherContent
import com.lukic.weatherapp.core.ui.weather.WeatherLoadFailed
import com.lukic.weatherapp.core.ui.weather.WeatherLoading
import com.lukic.weatherapp.core.ui.weather.refreshFailedMessage

@Composable
internal fun HomeRoute(
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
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
        onSearchClick = onSearchClick,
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
    onSearchClick: () -> Unit,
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
        // Search is available in every state, also before location access is granted.
        topBar = {
            SearchBarButton(
                text = stringResource(R.string.home_search),
                onClick = onSearchClick,
                modifier = Modifier
                    .statusBarsPadding()
                    .padding(horizontal = WeatherTheme.dimensions.spacing.large)
                    .padding(top = WeatherTheme.dimensions.spacing.small),
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        val contentModifier = Modifier.padding(innerPadding)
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
                contentPadding = innerPadding,
            )
        }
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
private const val LOCATION_PERMISSION = Manifest.permission.ACCESS_COARSE_LOCATION
