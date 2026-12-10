package com.lukic.weatherapp.feature.search

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.result.NetworkError
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SearchScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /** Every interaction also runs Google's Accessibility Test Framework over the screen. */
    @Before
    fun enableAccessibilityChecks() {
        composeTestRule.enableAccessibilityChecks()
    }

    private val calls = mutableListOf<String>()

    private fun setContent(uiState: SearchUiState, query: String = "") {
        composeTestRule.setContent {
            WeatherTheme {
                SearchScreen(
                    query = query,
                    uiState = uiState,
                    onQueryChange = { calls += "query:$it" },
                    onBack = { calls += "back" },
                    onCityClick = { calls += "open:${it.name}" },
                    onRecentCityRemove = { calls += "remove:${it.name}" },
                    onRecentCitiesClear = { calls += "clear" },
                    onRetry = { calls += "retry" },
                )
            }
        }
    }

    @Test
    fun recentCities_canBeOpenedRemovedAndCleared() {
        setContent(SearchUiState(recentCities = listOf(SearchPreviewData.split, SearchPreviewData.zagreb)))

        composeTestRule.onNodeWithText("Split").performClick()
        composeTestRule.onNodeWithContentDescription("Remove Zagreb").performClick()
        composeTestRule.onNodeWithText("Clear all").performClick()

        assertEquals(listOf("open:Split", "remove:Zagreb", "clear"), calls.filterNot { it.startsWith("query:") })
    }

    @Test
    fun withoutRecentCities_showsAHint() {
        setContent(SearchUiState())

        composeTestRule.onNodeWithText("Find the weather anywhere by searching for a city.").assertIsDisplayed()
    }

    @Test
    fun results_showRegionAndCountryAndOpenTheCity() {
        setContent(
            SearchUiState(
                results = SearchResults.Found(listOf(SearchPreviewData.vienna, SearchPreviewData.viennaVirginia)),
            ),
            query = "Vienna",
        )

        composeTestRule.onNodeWithText("Austria").assertIsDisplayed()
        composeTestRule.onNodeWithText("Virginia, United States").performClick()

        assertEquals("open:Vienna", calls.last())
    }

    @Test
    fun noMatches_isExplained() {
        setContent(SearchUiState(results = SearchResults.NoMatches), query = "zzqqxx")

        composeTestRule.onNodeWithText("No cities found").assertIsDisplayed()
    }

    @Test
    fun resultsThatReplaceEachOther_areAnnouncedPolitely() {
        val uiState = mutableStateOf(SearchUiState(results = SearchResults.Loading))
        composeTestRule.setContent {
            WeatherTheme {
                SearchScreen(
                    query = "zzqqxx",
                    uiState = uiState.value,
                    onQueryChange = {},
                    onBack = {},
                    onCityClick = {},
                    onRecentCityRemove = {},
                    onRecentCitiesClear = {},
                    onRetry = {},
                )
            }
        }
        val inPoliteLiveRegion = hasAnyAncestor(
            SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite),
        )

        uiState.value = SearchUiState(results = SearchResults.NoMatches)
        composeTestRule.onNode(hasText("No cities found") and inPoliteLiveRegion).assertIsDisplayed()

        uiState.value = SearchUiState(results = SearchResults.Failed(NetworkError.NoInternet))
        composeTestRule.onNode(hasText("You're offline") and inPoliteLiveRegion).assertIsDisplayed()
    }

    @Test
    fun failure_offersRetry() {
        setContent(SearchUiState(results = SearchResults.Failed(NetworkError.NoInternet)), query = "Vienna")

        composeTestRule.onNodeWithText("You're offline").assertIsDisplayed()
        composeTestRule.onNodeWithText("Try again").performClick()

        assertEquals("retry", calls.last())
    }

    @Test
    fun typingReportsTheQueryAndBackLeaves() {
        setContent(SearchUiState())

        composeTestRule.onNodeWithText("Search for a city").performTextInput("Vienna")
        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(listOf("query:Vienna", "back"), calls.filterNot { it == "query:" })
    }
}
