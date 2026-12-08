package com.lukic.weatherapp.core.ui.weather

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LoadingIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.lukic.weatherapp.core.designsystem.component.MessageState
import com.lukic.weatherapp.core.designsystem.component.MessageStateButton
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.ui.R

/** Full-screen loading state of a weather screen. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class) // LoadingIndicator
@Composable
fun WeatherLoading(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.weather_loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        LoadingIndicator(modifier = Modifier.semantics { contentDescription = description })
    }
}

/** Full-screen state when weather couldn't be loaded and nothing is cached: offline or unavailable, with retry. */
@Composable
fun WeatherLoadFailed(error: NetworkError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val offline = error.isConnectivityProblem()
    MessageState(
        icon = WeatherIcons.Offline,
        title = stringResource(
            if (offline) R.string.weather_error_offline_title else R.string.weather_error_generic_title,
        ),
        body = stringResource(
            if (offline) R.string.weather_error_offline_body else R.string.weather_error_generic_body,
        ),
        modifier = modifier,
    ) {
        MessageStateButton(stringResource(R.string.weather_retry), onRetry)
    }
}

/** Snackbar text for a refresh that failed while cached weather stays on screen. */
@Composable
fun refreshFailedMessage(error: NetworkError): String = stringResource(
    if (error.isConnectivityProblem()) R.string.weather_message_offline else R.string.weather_message_refresh_failed,
)

private fun NetworkError.isConnectivityProblem() = this == NetworkError.NoInternet || this == NetworkError.Timeout
