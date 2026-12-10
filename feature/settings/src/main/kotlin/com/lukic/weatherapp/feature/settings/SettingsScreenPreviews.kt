package com.lukic.weatherapp.feature.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme

@PreviewLightDark
@Composable
private fun SettingsPreview() {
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

@PreviewLightDark
@Composable
private fun SettingsNotificationsBlockedPreview() {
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

@PreviewLightDark
@Composable
private fun SettingsNoLocationPreview() {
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

@PreviewLightDark
@Composable
private fun SettingsNotificationTypeBlockedPreview() {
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
