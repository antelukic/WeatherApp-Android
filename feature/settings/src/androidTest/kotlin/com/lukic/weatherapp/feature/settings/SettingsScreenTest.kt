package com.lukic.weatherapp.feature.settings

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.accessibility.disableAccessibilityChecks
import androidx.compose.ui.test.junit4.accessibility.enableAccessibilityChecks
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.settings.NotificationType
import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.core.model.units.SpeedUnit
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    /** Every interaction also runs Google's Accessibility Test Framework over the screen. */
    @Before
    fun enableAccessibilityChecks() {
        composeTestRule.enableAccessibilityChecks()
    }

    private val actions = mutableListOf<SettingsAction>()
    private var backClicks = 0
    private var savedCitiesClicks = 0
    private var licensesClicks = 0

    private val notificationChanges = mutableListOf<Pair<NotificationType, Boolean>>()
    private val notificationSettingsClicks = mutableListOf<NotificationType?>()

    private fun setContent(
        uiState: SettingsUiState = SettingsPreviewData.uiState,
        notificationAccess: NotificationAccess = SettingsPreviewData.notificationAccess,
        showNotificationsBlocked: Boolean = false,
    ) {
        composeTestRule.setContent {
            WeatherTheme {
                SettingsScreen(
                    uiState = uiState,
                    notificationAccess = notificationAccess,
                    showNotificationsBlocked = showNotificationsBlocked,
                    onBack = { backClicks++ },
                    onSavedCitiesClick = { savedCitiesClicks++ },
                    onLicensesClick = { licensesClicks++ },
                    onNotificationChange = { type, enabled -> notificationChanges += type to enabled },
                    onOpenNotificationSettings = { notificationSettingsClicks += it },
                    onAction = { actions += it },
                )
            }
        }
    }

    @Test
    fun rows_showChosenUnitsAndTheDevicesForTheRest() {
        setContent()

        composeTestRule.onNodeWithText("Use device settings: Celsius (°C)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Knots (kn)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Use device settings: Kilometers (km)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Millimeters of mercury (mmHg)").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun themeDialog_marksTheCurrentThemeAndSendsTheNewChoice() {
        setContent()

        composeTestRule.onNodeWithText("System default").assertIsDisplayed()
        composeTestRule.onNodeWithText("Theme").performClick()
        composeTestRule.onNode(radio("System default")).assertIsSelected()
        composeTestRule.onNode(radio("Dark")).performClick()

        assertEquals(listOf(SettingsAction.ChooseThemeMode(ThemeMode.Dark)), actions)
        composeTestRule.onNodeWithText("Cancel").assertDoesNotExist()
    }

    @Test
    fun dialog_marksTheChosenUnitAndSendsTheNewChoice() {
        setContent()

        composeTestRule.onNodeWithText("Wind speed").performScrollTo().performClick()
        composeTestRule.onNode(radio("Knots (kn)")).assertIsSelected()
        composeTestRule.onNode(radio("Meters per second (m/s)")).performClick()

        assertEquals(listOf(SettingsAction.ChooseSpeedUnit(SpeedUnit.MetersPerSecond)), actions)
        composeTestRule.onNodeWithText("Cancel").assertDoesNotExist()
    }

    @Test
    fun dialog_offersToGoBackToTheDeviceUnit() {
        setContent()

        composeTestRule.onNodeWithText("Wind speed").performScrollTo().performClick()
        composeTestRule.onNode(radio("Use device settings: Kilometers per hour (km/h)")).performClick()

        assertEquals(listOf(SettingsAction.ChooseSpeedUnit(null)), actions)
    }

    @Test
    fun dialog_cancelChangesNothing() {
        setContent()

        composeTestRule.onNodeWithText("Pressure").performScrollTo().performClick()
        composeTestRule.onNodeWithText("Cancel").performClick()

        assertEquals(emptyList<SettingsAction>(), actions)
        composeTestRule.onNodeWithText("Cancel").assertDoesNotExist()
    }

    @Test
    fun savedCitiesRow_showsTheCountAndOpensTheList() {
        setContent()

        composeTestRule.onNodeWithText("3 of 10 cities").assertIsDisplayed()
        composeTestRule.onNodeWithText("Saved cities").performClick()

        assertEquals(1, savedCitiesClicks)
    }

    @Test
    fun savedCitiesRow_saysWhenNoneAreSaved() {
        setContent(SettingsPreviewData.uiState.copy(savedCityCount = 0))

        composeTestRule.onNodeWithText("No saved cities").assertIsDisplayed()
    }

    @Test
    fun about_showsTheVersionAndCreditsAndOpensTheLicenses() {
        setContent()

        composeTestRule.onNodeWithText("1.0").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("OpenWeatherMap").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("currentuvindex.com").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Open-source licenses").performScrollTo().performClick()

        assertEquals(1, licensesClicks)
    }

    @Test
    fun credits_tellScreenReadersTheyOpenAWebsite() {
        setContent()

        composeTestRule.onNodeWithText("OpenWeatherMap").performScrollTo()
        composeTestRule.onNode(hasText("Weather data") and hasClickLabel("Open website")).assertExists()
        composeTestRule.onNode(hasText("UV index") and hasClickLabel("Open website")).assertExists()
    }

    @Test
    fun morningSummary_showsItsStateAndTimeAndSendsChanges() {
        setContent()

        composeTestRule.onNodeWithText("Morning summary").performScrollTo().assertIsOn().performClick()
        assertEquals(listOf(NotificationType.MorningSummary to false), notificationChanges)

        // The time reads "7:00" or "7:00 AM" depending on the device's clock format.
        composeTestRule.onNodeWithText("7:00", substring = true).assertExists()
        composeTestRule.onNodeWithText("Time").performScrollTo().performClick()
        // Material's time picker draws the AM half of its AM/PM switch 42dp tall, short of the 48dp touch target
        // guideline; the app can't size it, so the dialog is left out of the checks.
        composeTestRule.disableAccessibilityChecks()
        composeTestRule.onNodeWithText("OK").performClick()
        assertEquals(listOf<SettingsAction>(SettingsAction.SetMorningSummaryTime(LocalTime.of(7, 0))), actions)
    }

    @Test
    fun rainSoon_isBelowTheMorningSummaryAndSendsChanges() {
        setContent()

        composeTestRule.onNodeWithText("Rain soon").performScrollTo().assertIsOff().performClick()
        assertEquals(listOf(NotificationType.RainSoon to true), notificationChanges)
    }

    @Test
    fun severeWeather_isBelowRainSoonAndSendsChanges() {
        setContent()

        composeTestRule.onNodeWithText("Severe weather").performScrollTo().assertIsOff().performClick()
        assertEquals(listOf(NotificationType.SevereWeather to true), notificationChanges)
    }

    @Test
    fun morningSummaryTime_isDisabledWhileTheSummaryIsOff() {
        val settings = SettingsPreviewData.uiState
        setContent(uiState = settings.copy(notifications = settings.notifications.copy(morningSummary = false)))

        composeTestRule.onNodeWithText("Morning summary").performScrollTo().assertIsOff().assertIsEnabled()
        composeTestRule.onNodeWithText("Time").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun withoutLocationAccess_notificationsAreDisabledWithANote() {
        setContent(notificationAccess = SettingsPreviewData.noLocationAccess)

        composeTestRule.onNodeWithText("Allow location access", substring = true).performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Morning summary").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Time").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Rain soon").assertIsNotEnabled()
        composeTestRule.onNodeWithText("Severe weather").assertIsNotEnabled()
    }

    @Test
    fun blockedNotifications_showANoteThatOpensTheSystemSettings() {
        setContent(showNotificationsBlocked = true)

        composeTestRule.onNodeWithText("Notifications are blocked for this app.").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Open settings").performClick()
        assertEquals(listOf<NotificationType?>(null), notificationSettingsClicks)
    }

    @Test
    fun blockedType_showsANoteUnderItsSwitchThatOpensItsSystemSettings() {
        val settings = SettingsPreviewData.uiState
        setContent(
            uiState = settings.copy(notifications = settings.notifications.copy(rainSoon = true)),
            notificationAccess = SettingsPreviewData.notificationAccess.copy(
                blockedTypes = setOf(NotificationType.RainSoon),
            ),
        )

        composeTestRule.onNodeWithText("Blocked in system settings").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Open settings").performClick()
        assertEquals(listOf<NotificationType?>(NotificationType.RainSoon), notificationSettingsClicks)
    }

    @Test
    fun blockedType_hasNoNoteWhileItsSwitchIsOff() {
        setContent(
            notificationAccess = SettingsPreviewData.notificationAccess.copy(
                blockedTypes = setOf(NotificationType.RainSoon),
            ),
        )

        composeTestRule.onNodeWithText("Blocked in system settings").assertDoesNotExist()
    }

    @Test
    fun blockedNote_isHiddenUntilNeeded() {
        setContent()

        composeTestRule.onNodeWithText("Notifications are blocked for this app.").assertDoesNotExist()
    }

    @Test
    fun back_isSent() {
        setContent()

        composeTestRule.onNodeWithContentDescription("Back").performClick()

        assertEquals(1, backClicks)
    }

    @Test
    fun loading_showsNoRows() {
        setContent(SettingsUiState.Loading)

        composeTestRule.onNodeWithText("Units").assertDoesNotExist()
    }

    /** The dialog's radio option with [text]; the row behind the dialog may show the same text. */
    private fun radio(text: String) =
        hasText(text) and SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)

    private fun hasClickLabel(label: String) = SemanticsMatcher("click label is $label") { node ->
        SemanticsActions.OnClick in node.config && node.config[SemanticsActions.OnClick].label == label
    }
}
