package com.lukic.weatherapp.feature.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.android.tools.screenshot.PreviewTest
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.result.LocationError
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import com.lukic.weatherapp.core.ui.weather.WeatherPreviewData

/** Reference images live in src/screenshotTestDebug/reference; update with `updateDebugScreenshotTest`. */
class HomeScreenScreenshotTest {

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun Success() = Screen(HomePreviewData.success)

    @PreviewTest
    @Preview(name = "Imperial, clear night")
    @Composable
    private fun SuccessImperialNight() = Screen(
        HomePreviewData.success.copy(
            weather = WeatherPreviewData.weather.copy(condition = WeatherCondition.Clear, isDay = false),
            units = UnitPreferences(
                temperature = TemperatureUnit.Fahrenheit,
                speed = SpeedUnit.MilesPerHour,
                distance = DistanceUnit.Miles,
                pressure = PressureUnit.InchesOfMercury,
            ),
        ),
    )

    @PreviewTest
    @Preview(name = "Tablet", device = "spec:width=1280dp,height=800dp,dpi=240")
    @Composable
    private fun SuccessTablet() = Screen(HomePreviewData.success)

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun PermissionRequired() = Screen(HomeUiState.PermissionRequired(permanentlyDenied = false))

    @PreviewTest
    @Preview
    @Composable
    private fun PermissionPermanentlyDenied() = Screen(HomeUiState.PermissionRequired(permanentlyDenied = true))

    @PreviewTest
    @Preview
    @Composable
    private fun LocationDisabled() = Screen(HomeUiState.LocationUnavailable(LocationError.ServicesDisabled))

    @PreviewTest
    @Preview
    @Composable
    private fun Offline() = Screen(HomeUiState.LoadFailed(NetworkError.NoInternet))

    @PreviewTest
    @Preview
    @Composable
    private fun WithSavedCities() = Screen(HomePreviewData.success, savedCities = HomePreviewData.savedCities)

    @Composable
    private fun Screen(uiState: HomeUiState, savedCities: List<City> = emptyList()) {
        WeatherTheme {
            HomeScreen(
                uiState = uiState,
                savedCities = savedCities,
                savedCityPage = { _, _, _ -> },
                onRequestPermission = {},
                onOpenAppSettings = {},
                onOpenLocationSettings = {},
                onRefresh = {},
                onRetry = {},
                onMessageDismiss = {},
                onSearchClick = {},
                onSettingsClick = {},
            )
        }
    }
}
