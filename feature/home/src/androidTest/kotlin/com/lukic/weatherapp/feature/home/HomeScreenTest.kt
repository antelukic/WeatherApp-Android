package com.lukic.weatherapp.feature.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.result.LocationError
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.ui.weather.WeatherPreviewData
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /** Every interaction also runs Google's Accessibility Test Framework over the screen. */
    @Before
    fun enableAccessibilityChecks() {
        composeTestRule.enableAccessibilityChecks()
    }

    private val calls = mutableListOf<String>()

    private fun setContent(uiState: HomeUiState, savedCities: List<City> = emptyList()) {
        composeTestRule.setContent {
            WeatherTheme {
                HomeScreen(
                    uiState = uiState,
                    savedCities = savedCities,
                    savedCityPage = { city, padding, _ -> Text("Saved page: ${city.name}", Modifier.padding(padding)) },
                    onRequestPermission = { calls += "requestPermission" },
                    onOpenAppSettings = { calls += "openAppSettings" },
                    onOpenLocationSettings = { calls += "openLocationSettings" },
                    onRefresh = { calls += "refresh" },
                    onRetry = { calls += "retry" },
                    onMessageDismiss = { calls += "messageDismiss" },
                    onSearchClick = { calls += "search" },
                    onSettingsClick = { calls += "settings" },
                )
            }
        }
    }

    @Test
    fun savedCities_areSwipedToAfterTheCurrentLocation() {
        setContent(HomePreviewData.success, savedCities = HomePreviewData.savedCities)
        composeTestRule.onNodeWithContentDescription("Location 1 of 3").assertIsDisplayed()

        swipeToNextPage()

        composeTestRule.onNodeWithText("Saved page: Vienna").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Location 2 of 3").assertIsDisplayed()
    }

    @Test
    fun removingSavedCities_fallsBackToTheCurrentLocationPage() {
        var savedCities by mutableStateOf(HomePreviewData.savedCities)
        composeTestRule.setContent {
            WeatherTheme {
                HomeScreen(
                    uiState = HomePreviewData.success,
                    savedCities = savedCities,
                    savedCityPage = { city, padding, _ -> Text("Saved page: ${city.name}", Modifier.padding(padding)) },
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
        swipeToNextPage()
        composeTestRule.onNodeWithText("Saved page: Vienna").performTouchInput { swipeLeft() }
        composeTestRule.onNodeWithText("Saved page: Zagreb").assertIsDisplayed()

        // Unsaving from the city's own page, then all of them.
        savedCities = HomePreviewData.savedCities.take(1)
        composeTestRule.waitForIdle()
        savedCities = emptyList()

        composeTestRule.onNodeWithText("Split, Croatia").assertIsDisplayed()
    }

    @Test
    fun theRestoredPage_isKeptWhenSavedCitiesAreReadAfterARestore() {
        val restorationTester = StateRestorationTester(composeTestRule)
        var restored = false
        lateinit var savedCities: MutableState<List<City>?>
        restorationTester.setContent {
            // A restored screen starts without saved cities, as a new process has to read them again.
            savedCities = remember { mutableStateOf(if (restored) null else HomePreviewData.savedCities) }
            WeatherTheme {
                HomeScreen(
                    uiState = HomePreviewData.success,
                    savedCities = savedCities.value,
                    savedCityPage = { city, padding, _ -> Text("Saved page: ${city.name}", Modifier.padding(padding)) },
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
        swipeToNextPage()
        composeTestRule.onNodeWithText("Saved page: Vienna").assertIsDisplayed()

        restored = true
        restorationTester.emulateSavedInstanceStateRestore()
        composeTestRule.onNodeWithText("Split, Croatia").assertIsDisplayed()
        savedCities.value = HomePreviewData.savedCities

        composeTestRule.onNodeWithText("Saved page: Vienna").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Location 2 of 3").assertIsDisplayed()
    }

    @Test
    fun header_showsThePlaceOfTheShownPage() {
        setContent(HomePreviewData.success, savedCities = HomePreviewData.savedCities)
        composeTestRule.onNodeWithText("Split, Croatia").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Your current location").assertIsDisplayed()

        swipeToNextPage()

        composeTestRule.onNodeWithText("Vienna, Austria").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Your current location").assertDoesNotExist()
    }

    @Test
    fun header_beforeTheWeatherIsKnown_showsAGenericTitle() {
        setContent(HomeUiState.Loading)

        composeTestRule.onNodeWithText("Current location").assertIsDisplayed()
    }

    @Test
    fun collapsedHeader_offersSearchAndSettingsButtons() {
        setContent(HomePreviewData.success)
        // Expanded, search is the bar (its text), not a button.
        composeTestRule.onNodeWithContentDescription("Search for a city").assertDoesNotExist()

        composeTestRule.onNodeWithContentDescription("21°C, Partly cloudy").performTouchInput { swipeUp() }
        composeTestRule.onNodeWithContentDescription("Search for a city").performClick()
        composeTestRule.onNodeWithContentDescription("Settings").performClick()

        assertEquals(listOf("search", "settings"), calls)
        composeTestRule.onNodeWithText("Search for a city").assertDoesNotExist()
    }

    /** Swipes the pager from the current location's page (its weather card) to the next one. */
    private fun swipeToNextPage() {
        composeTestRule.onNodeWithContentDescription("21°C, Partly cloudy").performTouchInput { swipeLeft() }
    }

    @Test
    fun withoutSavedCities_thereAreNoPageDots() {
        setContent(HomePreviewData.success)

        composeTestRule.onNodeWithContentDescription("Location 1 of 1").assertDoesNotExist()
    }

    @Test
    fun searchBar_opensSearch() {
        setContent(HomeUiState.PermissionRequired(permanentlyDenied = false))

        composeTestRule.onNodeWithText("Search for a city").performClick()

        assertEquals(listOf("search"), calls)
    }

    @Test
    fun settingsGear_opensSettingsOnly() {
        setContent(HomeUiState.PermissionRequired(permanentlyDenied = false))

        composeTestRule.onNodeWithContentDescription("Settings").performClick()

        assertEquals(listOf("settings"), calls)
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
        composeTestRule.onNodeWithContentDescription("21°C, Partly cloudy").assertIsDisplayed()
        scrollTo(hasText("1013 hPa"))
        composeTestRule.onNodeWithText("64%").assertIsDisplayed()
        composeTestRule.onNodeWithText("14 km/h").assertIsDisplayed()
        composeTestRule.onNodeWithText("1013 hPa").assertIsDisplayed()
    }

    @Test
    fun success_showsHourlyForecast() {
        setContent(HomePreviewData.success)

        scrollTo(hasText("Next 24 hours"))
        composeTestRule.onNodeWithText("Next 24 hours").assertIsDisplayed()
        composeTestRule
            .onNodeWithContentDescription("60% chance of precipitation", substring = true)
            .assertIsDisplayed()
    }

    @Test
    fun success_showsDailyForecast() {
        setContent(HomePreviewData.success)

        scrollTo(hasContentDescription("Thursday", substring = true))
        composeTestRule
            .onNodeWithContentDescription(
                "Thursday, Thunderstorm, High 21°, low 14°, 90% chance of precipitation",
            )
            .assertIsDisplayed()
    }

    @Test
    fun success_withoutForecast_hidesForecastSections() {
        setContent(HomePreviewData.success.copy(forecast = null))

        scrollTo(hasText("Details"))
        composeTestRule.onNodeWithText("Next 24 hours").assertDoesNotExist()
        composeTestRule.onNodeWithText("Next days").assertDoesNotExist()
    }

    /** Scrolls the weather list (the first vertically scrolling container) until [matcher] is shown. */
    private fun scrollTo(matcher: SemanticsMatcher) {
        composeTestRule
            .onAllNodes(
                hasScrollToNodeAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange),
            )
            .onFirst()
            .performScrollToNode(matcher)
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
        weather = WeatherPreviewData.weather.copy(locationName = locationName, countryCode = countryCode),
    )

    @Test
    fun success_showsAndDismissesMessage() {
        setContent(HomePreviewData.success.copy(message = HomeMessage.RefreshFailed(NetworkError.NoInternet)))

        composeTestRule.onNodeWithText("You're offline. Showing the last saved weather.").assertIsDisplayed()
        composeTestRule.waitUntil(timeoutMillis = 10_000) { "messageDismiss" in calls }
    }
}
