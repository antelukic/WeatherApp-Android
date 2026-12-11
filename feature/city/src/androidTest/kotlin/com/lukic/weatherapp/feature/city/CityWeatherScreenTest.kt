package com.lukic.weatherapp.feature.city

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.location.SavedCityStatus
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.ui.weather.WeatherPreviewData
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CityWeatherScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /** Every interaction also runs Google's Accessibility Test Framework over the screen. */
    @Before
    fun enableAccessibilityChecks() {
        composeTestRule.enableAccessibilityChecks()
    }

    private val calls = mutableListOf<String>()

    private val successState = CityWeatherUiState.Success(
        weather = WeatherPreviewData.weather.copy(countryCode = "AT"),
        forecast = WeatherPreviewData.forecast,
        units = UnitPreferences.Metric,
        isRefreshing = false,
        refreshError = null,
    )

    private fun setContent(uiState: CityWeatherUiState, saveState: SavedCityStatus = SavedCityStatus()) {
        composeTestRule.setContent {
            WeatherTheme {
                CityWeatherScreen(
                    city = CityPreviewData.vienna,
                    uiState = uiState,
                    saveState = saveState,
                    onBack = { calls += "back" },
                    onSaveToggle = { calls += "toggle" },
                    onRefresh = { calls += "refresh" },
                    onRefreshErrorDismiss = { calls += "dismiss" },
                )
            }
        }
    }

    @Test
    fun bookmark_savesAndShowsWhenSaved() {
        setContent(CityWeatherUiState.Loading)
        composeTestRule.onNodeWithContentDescription("Save city").performClick()
        assertEquals(listOf("toggle"), calls)
    }

    @Test
    fun bookmark_offersToRemoveASavedCity() {
        setContent(CityWeatherUiState.Loading, saveState = SavedCityStatus(isSaved = true))

        composeTestRule.onNodeWithContentDescription("Remove from saved cities").assertIsEnabled()
    }

    @Test
    fun bookmark_isDisabledAndExplainedAtTheLimit() {
        setContent(CityWeatherUiState.Loading, saveState = SavedCityStatus(isLimitReached = true))

        composeTestRule
            .onNodeWithContentDescription("You can save up to 10 cities. Remove one to add another.")
            .assertIsNotEnabled()
    }

    @Test
    fun success_showsTheSearchedNameAndGoesBack() {
        setContent(successState)

        composeTestRule.onNodeWithText("Vienna, Austria").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf("back"), calls)
    }

    @Test
    fun scrollingTheWeather_collapsesTheBarToBackNameAndSave() {
        setContent(successState)
        composeTestRule.onNodeWithText("Updated", substring = true).assertIsDisplayed()

        composeTestRule.onRoot().performTouchInput { swipeUp() }

        // Folded away and hidden from screen readers; the rest of the bar stays.
        composeTestRule.onNodeWithText("Updated", substring = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("Vienna, Austria").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Back").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Save city").assertIsDisplayed()
    }

    @Test
    fun loadFailure_offersRetry() {
        setContent(CityWeatherUiState.LoadFailed(NetworkError.Server(503)))

        composeTestRule.onNodeWithText("Weather is unavailable").assertIsDisplayed()
        composeTestRule.onNodeWithText("Try again").performClick()

        assertEquals(listOf("refresh"), calls)
    }

    @Test
    fun refreshError_isShownAndDismissed() {
        setContent(
            CityWeatherUiState.Success(
                weather = WeatherPreviewData.weather,
                forecast = null,
                units = UnitPreferences.Metric,
                isRefreshing = false,
                refreshError = NetworkError.NoInternet,
            ),
        )

        composeTestRule.onNodeWithText("You're offline. Showing the last saved weather.").assertIsDisplayed()
        composeTestRule.waitUntil(timeoutMillis = 10_000) { "dismiss" in calls }
    }
}
