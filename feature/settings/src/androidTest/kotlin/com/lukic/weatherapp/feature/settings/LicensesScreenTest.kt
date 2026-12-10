package com.lukic.weatherapp.feature.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.feature.settings.licenses.LicensesPreviewData
import com.lukic.weatherapp.feature.settings.licenses.LicensesScreen
import com.lukic.weatherapp.feature.settings.licenses.LicensesUiState
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LicensesScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /** Every interaction also runs Google's Accessibility Test Framework over the screen. */
    @Before
    fun enableAccessibilityChecks() {
        composeTestRule.enableAccessibilityChecks()
    }

    private var backClicks = 0

    private fun setContent(uiState: LicensesUiState = LicensesPreviewData.success) {
        composeTestRule.setContent {
            WeatherTheme {
                LicensesScreen(uiState = uiState, onBack = { backClicks++ })
            }
        }
    }

    @Test
    fun rows_showVersionAndLicense() {
        setContent()

        composeTestRule.onNodeWithText("3.6.2 · Apache License 2.0").assertIsDisplayed()
        // Without a version, only the license.
        composeTestRule.onNodeWithText("Material Symbols").assertIsDisplayed()
    }

    @Test
    fun tappingALibrary_showsItsLicenseTextAndWebsite() {
        setContent()

        composeTestRule.onNodeWithText("ktor-client-core").performClick()

        composeTestRule.onNodeWithText("Licensed under the Apache License", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Website").assertIsDisplayed()
        composeTestRule.onNodeWithText("Close").performClick()
        composeTestRule.onNodeWithText("Close").assertDoesNotExist()
    }

    @Test
    fun aLicenseWithoutText_linksToIt() {
        setContent()

        composeTestRule.onNodeWithText("play-services-location").performClick()

        composeTestRule.onNodeWithText("View license").assertIsDisplayed()
        composeTestRule.onNodeWithText("Website").assertDoesNotExist()
    }

    @Test
    fun back_isSent() {
        setContent()

        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, backClicks)
    }
}
