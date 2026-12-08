package com.lukic.weatherapp.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.result.LocationError
import com.lukic.weatherapp.core.model.result.NetworkError

@Composable
private fun HomeScreenPreview(uiState: HomeUiState) {
    WeatherTheme {
        HomeScreen(
            uiState = uiState,
            onRequestPermission = {},
            onOpenAppSettings = {},
            onOpenLocationSettings = {},
            onRefresh = {},
            onRetry = {},
            onMessageDismiss = {},
            onSearchClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun SuccessPreview() = HomeScreenPreview(HomePreviewData.success)

@PreviewLightDark
@Composable
private fun PermissionRequiredPreview() = HomeScreenPreview(HomeUiState.PermissionRequired(permanentlyDenied = false))

@PreviewLightDark
@Composable
private fun LocationDisabledPreview() =
    HomeScreenPreview(HomeUiState.LocationUnavailable(LocationError.ServicesDisabled))

@PreviewLightDark
@Composable
private fun OfflinePreview() = HomeScreenPreview(HomeUiState.LoadFailed(NetworkError.NoInternet))
