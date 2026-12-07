package com.lukic.weatherapp.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.result.LocationError
import com.lukic.weatherapp.core.model.result.NetworkError
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun setContent(uiState: HomeUiState) {
        composeTestRule.setContent {
            WeatherTheme {
                HomeScreen(
                    uiState = uiState,
                    onRequestPermission = { calls += "requestPermission" },
                    onOpenAppSettings = { calls += "openAppSettings" },
                    onOpenLocationSettings = { calls += "openLocationSettings" },
                    onRefresh = { calls += "refresh" },
                    onRetry = { calls += "retry" },
                    onMessageDismiss = { calls += "messageDismiss" },
                )
            }
        }
    }

    @Test
    fun permissionRequired_requestsPermission() {
        setContent(HomeUiState.PermissionRequired(permanentlyDenied = false))

        composeTestRule.onNodeWithText("See the weather where you are").assertIsDisplayed()
        composeTestRule.onNodeWithText("Allow location access").performClick()

        assertEquals(listOf("requestPermission"), calls)
    }

    @Test
    fun permissionPermanentlyDenied_opensAppSettings() {
        setContent(HomeUiState.PermissionRequired(permanentlyDenied = true))

        composeTestRule.onNodeWithText("Open settings").performClick()

        assertEquals(listOf("openAppSettings"), calls)
    }

    @Test
    fun locationServicesDisabled_opensLocationSettings() {
        setContent(HomeUiState.LocationUnavailable(LocationError.ServicesDisabled))

        composeTestRule.onNodeWithText("Location is turned off").assertIsDisplayed()
        composeTestRule.onNodeWithText("Turn on location").performClick()

        assertEquals(listOf("openLocationSettings"), calls)
    }

    @Test
    fun offline_showsRetry() {
        setContent(HomeUiState.LoadFailed(NetworkError.NoInternet))

        composeTestRule.onNodeWithText("You're offline").assertIsDisplayed()
        composeTestRule.onNodeWithText("Try again").performClick()

        assertEquals(listOf("retry"), calls)
    }

    @Test
    fun loading_showsIndicator() {
        setContent(HomeUiState.Loading)

        composeTestRule.onNodeWithContentDescription("Loading weather").assertIsDisplayed()
    }

    @Test
    fun success_showsCurrentWeatherAndDetails() {
        setContent(HomePreviewData.success)

        composeTestRule.onNodeWithText("Split, Croatia").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("21°C, Partly cloudy, H 24° · L 16°").assertIsDisplayed()
        composeTestRule.onNodeWithText("64%").assertIsDisplayed()
        composeTestRule.onNodeWithText("14 km/h").assertIsDisplayed()
        composeTestRule.onNodeWithText("1013 hPa").assertIsDisplayed()
    }

    @Test
    fun success_withoutCountry_showsPlaceNameOnly() {
        setContent(successWith(locationName = "Split", countryCode = null))

        composeTestRule.onNodeWithText("Split").assertIsDisplayed()
    }

    @Test
    fun success_withoutPlaceName_showsCountryOnly() {
        setContent(successWith(locationName = "", countryCode = "HR"))

        composeTestRule.onNodeWithText("Croatia").assertIsDisplayed()
    }

    @Test
    fun success_withoutPlaceNameOrCountry_showsGenericLabel() {
        setContent(successWith(locationName = "", countryCode = null))

        composeTestRule.onNodeWithText("Current location").assertIsDisplayed()
    }

    private fun successWith(locationName: String, countryCode: String?) = HomePreviewData.success.copy(
        weather = HomePreviewData.weather.copy(locationName = locationName, countryCode = countryCode),
    )

    @Test
    fun success_showsAndDismissesMessage() {
        setContent(HomePreviewData.success.copy(message = HomeMessage.RefreshFailed(NetworkError.NoInternet)))

        composeTestRule.onNodeWithText("You're offline. Showing the last saved weather.").assertIsDisplayed()
        composeTestRule.waitUntil(timeoutMillis = 10_000) { "messageDismiss" in calls }
    }
}
