package com.lukic.weatherapp.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.android.tools.screenshot.PreviewTest
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme

/** Reference images live in src/screenshotTestDebug/reference; update with `updateDebugScreenshotTest`. */
class SettingsScreenshotTest {

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun Settings() {
        WeatherTheme {
            SettingsScreen(
                uiState = SettingsPreviewData.uiState,
                notificationAccess = SettingsPreviewData.notificationAccess,
                showNotificationsBlocked = false,
                onBack = {},
                onSavedCitiesClick = {},
                onLicensesClick = {},
                onNotificationChange = { _, _ -> },
                onOpenNotificationSettings = {},
                onAction = {},
            )
        }
    }

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun NotificationsBlocked() {
        WeatherTheme {
            SettingsScreen(
                uiState = SettingsPreviewData.uiState,
                notificationAccess = SettingsPreviewData.notificationAccess.copy(notificationsEnabled = false),
                showNotificationsBlocked = true,
                onBack = {},
                onSavedCitiesClick = {},
                onLicensesClick = {},
                onNotificationChange = { _, _ -> },
                onOpenNotificationSettings = {},
                onAction = {},
            )
        }
    }

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun NoLocationAccess() {
        WeatherTheme {
            SettingsScreen(
                uiState = SettingsPreviewData.uiState,
                notificationAccess = SettingsPreviewData.noLocationAccess,
                showNotificationsBlocked = false,
                onBack = {},
                onSavedCitiesClick = {},
                onLicensesClick = {},
                onNotificationChange = { _, _ -> },
                onOpenNotificationSettings = {},
                onAction = {},
            )
        }
    }

    @PreviewTest
    @PreviewLightDark
    @Composable
    private fun NotificationTypeBlocked() {
        WeatherTheme {
            SettingsScreen(
                uiState = SettingsPreviewData.rainSoonOn,
                notificationAccess = SettingsPreviewData.rainSoonBlocked,
                showNotificationsBlocked = false,
                onBack = {},
                onSavedCitiesClick = {},
                onLicensesClick = {},
                onNotificationChange = { _, _ -> },
                onOpenNotificationSettings = {},
                onAction = {},
            )
        }
    }
}
