package com.lukic.weatherapp.feature.settings

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.feature.settings.savedcities.RemovedCity
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesAction
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesPreviewData
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesPreviewData.split
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesPreviewData.vienna
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesPreviewData.zagreb
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesScreen
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SavedCitiesScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /** Every interaction also runs Google's Accessibility Test Framework over the screen. */
    @Before
    fun enableAccessibilityChecks() {
        composeTestRule.enableAccessibilityChecks()
    }

    private val actions = mutableListOf<SavedCitiesAction>()
    private var backClicks = 0

    private fun setContent(uiState: SavedCitiesUiState = SavedCitiesPreviewData.success) {
        composeTestRule.setContent {
            WeatherTheme {
                SavedCitiesScreen(uiState = uiState, onBack = { backClicks++ }, onAction = { actions += it })
            }
        }
    }

    @Test
    fun rows_showNameAndRegionInOrder() {
        setContent()

        composeTestRule.onNodeWithText("Vienna").assertIsDisplayed()
        composeTestRule.onNodeWithText("Austria").assertIsDisplayed()
        composeTestRule.onNodeWithText("Split-Dalmatia, Croatia").assertIsDisplayed()
        composeTestRule.onNodeWithText("Zagreb").assertIsDisplayed()
    }

    @Test
    fun removeButton_sendsTheCity() {
        setContent()

        composeTestRule.onNodeWithContentDescription("Remove Split").performClick()

        assertEquals(listOf(SavedCitiesAction.Remove(split)), actions)
    }

    @Test
    fun longPressAndDrag_movesTheRow() {
        setContent()
        val rowHeight = composeTestRule.onNode(hasText("Vienna")).fetchSemanticsNode().size.height

        composeTestRule.onNode(hasText("Vienna")).performTouchInput {
            down(center)
            advanceEventTime(viewConfiguration.longPressTimeoutMillis + LONG_PRESS_MARGIN_MS)
            // In small steps, as a finger moves, so the row swaps with each neighbour in turn.
            repeat(DRAG_STEPS) { moveBy(Offset(0f, rowHeight * 2f / DRAG_STEPS)) }
            up()
        }

        composeTestRule.waitForIdle()
        assertEquals(listOf(SavedCitiesAction.Move(vienna, toIndex = 2)), actions)
    }

    @Test
    fun aQuickSwipeOnARow_movesNothing() {
        setContent()

        composeTestRule.onNode(hasText("Vienna")).performTouchInput { swipeDown() }

        composeTestRule.waitForIdle()
        assertEquals(emptyList<SavedCitiesAction>(), actions)
    }

    @Test
    fun screenReaderActions_moveARowOnePlace() {
        setContent()

        moveAction("Split", "Move up")
        moveAction("Split", "Move down")

        assertEquals(
            listOf(SavedCitiesAction.Move(split, toIndex = 0), SavedCitiesAction.Move(split, toIndex = 2)),
            actions,
        )
    }

    @Test
    fun screenReaderActions_stopAtTheListsEnds() {
        setContent()

        assertTrue(actionLabels("Vienna").none { it == "Move up" })
        assertTrue(actionLabels("Zagreb").none { it == "Move down" })
    }

    @Test
    fun removal_offersUndo() {
        setContent(SavedCitiesUiState.Success(listOf(vienna, zagreb), removed = RemovedCity(split, index = 1)))

        composeTestRule.onNodeWithText("Split removed").assertIsDisplayed()
        composeTestRule.onNodeWithText("Undo").performClick()

        composeTestRule.waitForIdle()
        assertEquals(listOf(SavedCitiesAction.Undo), actions)
    }

    @Test
    fun noCities_showsHowToSaveOne() {
        setContent(SavedCitiesPreviewData.empty)

        composeTestRule.onNodeWithText("No saved cities").assertIsDisplayed()
    }

    @Test
    fun back_isSent() {
        setContent()

        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, backClicks)
    }

    /** The screen reader actions of [city]'s row, which reads as one item. */
    private fun customActions(city: String) =
        composeTestRule.onNode(hasText(city)).fetchSemanticsNode().config.getOrElse(SemanticsActions.CustomActions) {
            emptyList()
        }

    private fun actionLabels(city: String) = customActions(city).map { it.label }

    private fun moveAction(city: String, label: String) {
        val action = customActions(city).first { it.label == label }
        composeTestRule.runOnIdle { action.action() }
    }

    private companion object {
        const val LONG_PRESS_MARGIN_MS = 100L
        const val DRAG_STEPS = 20
    }
}
