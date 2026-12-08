package com.lukic.weatherapp.feature.search

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.ui.weather.WeatherPreviewData
import com.lukic.weatherapp.feature.search.city.CityWeatherScreen
import com.lukic.weatherapp.feature.search.city.CityWeatherUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CityWeatherScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val calls = mutableListOf<String>()

    private fun setContent(uiState: CityWeatherUiState) {
        composeTestRule.setContent {
            WeatherTheme {
                CityWeatherScreen(
                    city = SearchPreviewData.vienna,
                    uiState = uiState,
                    onBack = { calls += "back" },
                    onRefresh = { calls += "refresh" },
                    onRefreshErrorDismiss = { calls += "dismiss" },
                )
            }
        }
    }

    @Test
    fun success_showsTheSearchedNameAndGoesBack() {
        setContent(
            CityWeatherUiState.Success(
                weather = WeatherPreviewData.weather.copy(countryCode = "AT"),
                forecast = WeatherPreviewData.forecast,
                units = UnitPreferences.Metric,
                isRefreshing = false,
                refreshError = null,
            ),
        )

        composeTestRule.onNodeWithText("Vienna, Austria").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf("back"), calls)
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
