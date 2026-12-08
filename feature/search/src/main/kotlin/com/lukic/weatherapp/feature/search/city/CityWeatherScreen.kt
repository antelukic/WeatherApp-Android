package com.lukic.weatherapp.feature.search.city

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.ui.weather.WeatherContent
import com.lukic.weatherapp.core.ui.weather.WeatherLoadFailed
import com.lukic.weatherapp.core.ui.weather.WeatherLoading
import com.lukic.weatherapp.core.ui.weather.refreshFailedMessage
import com.lukic.weatherapp.feature.search.R

@Composable
internal fun CityWeatherRoute(
    city: City,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CityWeatherViewModel = hiltViewModel<CityWeatherViewModel, CityWeatherViewModel.Factory>(
        creationCallback = { factory -> factory.create(city) },
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CityWeatherScreen(
        city = city,
        uiState = uiState,
        onBack = onBack,
        onRefresh = { viewModel.onAction(CityWeatherAction.Refresh) },
        onRefreshErrorDismiss = { viewModel.onAction(CityWeatherAction.DismissRefreshError) },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class) // TopAppBar
@Composable
internal fun CityWeatherScreen(
    city: City,
    uiState: CityWeatherUiState,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onRefreshErrorDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val refreshError = (uiState as? CityWeatherUiState.Success)?.refreshError
    val refreshErrorText = refreshError?.let { refreshFailedMessage(it) }
    val currentOnRefreshErrorDismiss by rememberUpdatedState(onRefreshErrorDismiss)
    LaunchedEffect(refreshError) {
        if (refreshErrorText != null) {
            snackbarHostState.showSnackbar(refreshErrorText)
            currentOnRefreshErrorDismiss()
        }
    }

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
                            contentDescription = stringResource(R.string.search_back),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        when (uiState) {
            CityWeatherUiState.Loading -> WeatherLoading(Modifier.padding(innerPadding))

            is CityWeatherUiState.LoadFailed -> WeatherLoadFailed(
                error = uiState.error,
                onRetry = onRefresh,
                modifier = Modifier.padding(innerPadding),
            )

            is CityWeatherUiState.Success -> WeatherContent(
                weather = uiState.weather,
                forecast = uiState.forecast,
                units = uiState.units,
                isRefreshing = uiState.isRefreshing,
                onRefresh = onRefresh,
                contentPadding = innerPadding,
                locationName = city.name,
                isCurrentLocation = false,
            )
        }
    }
}
