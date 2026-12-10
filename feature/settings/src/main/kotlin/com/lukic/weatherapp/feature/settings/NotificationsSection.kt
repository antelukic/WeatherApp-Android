package com.lukic.weatherapp.feature.settings

import android.text.format.DateFormat
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerDialogDefaults
import androidx.compose.material3.TimePickerDisplayMode
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import com.lukic.weatherapp.core.model.settings.NotificationType
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * The notification switches. Without location access they're disabled with a note; while notifications are
 * blocked and the user wants one ([showBlocked]), a note links to the system settings. A type the user blocked on
 * its own shows the same kind of note under its switch while that switch is on.
 */
@Composable
internal fun NotificationsSection(
    settings: NotificationSettings,
    access: NotificationAccess,
    showBlocked: Boolean,
    onNotificationChange: (NotificationType, Boolean) -> Unit,
    onTimeClick: () -> Unit,
    onOpenNotificationSettings: (NotificationType?) -> Unit,
) {
    val enabled = access.locationGranted
    Column {
        SectionHeader(stringResource(R.string.settings_notifications))
        when {
            !access.locationGranted -> SectionNote(
                text = stringResource(R.string.settings_notifications_need_location),
                modifier = Modifier.padding(bottom = WeatherTheme.dimensions.spacing.medium),
            )

            showBlocked -> BlockedNote(
                text = stringResource(R.string.settings_notifications_blocked),
                onOpenSettings = { onOpenNotificationSettings(null) },
            )
        }
        SettingsCard(
            rows = listOf(
                {
                    NotificationSwitch(
                        type = NotificationType.MorningSummary,
                        checked = settings.morningSummary,
                        access = access,
                        icon = WeatherIcons.Notifications,
                        title = R.string.settings_morning_summary,
                        description = R.string.settings_morning_summary_description,
                        onCheckedChange = onNotificationChange,
                        onOpenSettings = onOpenNotificationSettings,
                    )
                },
                {
                    SettingsNavigationRow(
                        icon = WeatherIcons.Time,
                        title = stringResource(R.string.settings_morning_summary_time),
                        summary = formatTime(settings.morningSummaryTime),
                        onClick = onTimeClick,
                        enabled = enabled && settings.morningSummary,
                    )
                },
                {
                    NotificationSwitch(
                        type = NotificationType.RainSoon,
                        checked = settings.rainSoon,
                        access = access,
                        icon = WeatherIcons.Rain,
                        title = R.string.settings_rain_soon,
                        description = R.string.settings_rain_soon_description,
                        onCheckedChange = onNotificationChange,
                        onOpenSettings = onOpenNotificationSettings,
                    )
                },
                {
                    NotificationSwitch(
                        type = NotificationType.SevereWeather,
                        checked = settings.severeWeather,
                        access = access,
                        icon = WeatherIcons.Thunderstorm,
                        title = R.string.settings_severe_weather,
                        description = R.string.settings_severe_weather_description,
                        onCheckedChange = onNotificationChange,
                        onOpenSettings = onOpenNotificationSettings,
                    )
                },
            ),
        )
    }
}

/** One notification type's switch row, followed by a note while the user blocked that type in the system. */
@Suppress("LongParameterList") // Row content and its two callbacks.
@Composable
private fun NotificationSwitch(
    type: NotificationType,
    checked: Boolean,
    access: NotificationAccess,
    @DrawableRes icon: Int,
    @StringRes title: Int,
    @StringRes description: Int,
    onCheckedChange: (NotificationType, Boolean) -> Unit,
    onOpenSettings: (NotificationType) -> Unit,
) {
    val enabled = access.locationGranted
    ListItem(
        checked = checked,
        onCheckedChange = { onCheckedChange(type, it) },
        enabled = enabled,
        leadingContent = { SettingsRowIcon(icon) },
        supportingContent = { Text(stringResource(description)) },
        trailingContent = { Switch(checked = checked, onCheckedChange = null, enabled = enabled) },
        // The switch sits in the middle of the row, also beside a description of several lines.
        verticalAlignment = Alignment.CenterVertically,
        colors = settingsRowColors(),
    ) {
        Text(stringResource(title))
    }
    // While all notifications are blocked, the note under the header covers every type.
    if (enabled && checked && access.isOnlyBlocked(type)) {
        BlockedNote(
            text = stringResource(R.string.settings_notification_type_blocked),
            onOpenSettings = { onOpenSettings(type) },
            // Under the row's text, inside the card.
            start = SettingsRowTextInset,
        )
    }
}

@Composable
private fun BlockedNote(
    text: String,
    onOpenSettings: () -> Unit,
    start: Dp = WeatherTheme.dimensions.spacing.extraLarge,
) {
    val spacing = WeatherTheme.dimensions.spacing
    Column(modifier = Modifier.padding(bottom = spacing.small)) {
        SectionNote(text = text, start = start)
        TextButton(
            onClick = onOpenSettings,
            // The button's text lines up with the note above it.
            modifier = Modifier.padding(
                start =
                    start - ButtonDefaults.TextButtonContentPadding.calculateStartPadding(LayoutDirection.Ltr),
            ),
        ) {
            Text(stringResource(R.string.settings_notifications_open_settings))
        }
    }
}

@Composable
private fun SectionNote(
    text: String,
    modifier: Modifier = Modifier,
    start: Dp = WeatherTheme.dimensions.spacing.extraLarge,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        // By default in line with the section's heading.
        modifier = modifier.padding(start = start, end = WeatherTheme.dimensions.spacing.extraLarge),
    )
}

/** "7:00" or "7:00 AM", following the device's 12/24-hour setting and language. */
@Composable
private fun formatTime(time: LocalTime): String {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    val is24Hour = DateFormat.is24HourFormat(context)
    val formatter = remember(locale, is24Hour) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, if (is24Hour) "Hm" else "hm"), locale)
    }
    return formatter.format(time)
}

/** Picks the morning summary time; [onConfirm] gets the picked time. */
@OptIn(ExperimentalMaterial3Api::class) // TimePickerDialog
@Composable
internal fun MorningSummaryTimeDialog(time: LocalTime, onConfirm: (LocalTime) -> Unit, onDismiss: () -> Unit) {
    val state = rememberTimePickerState(
        initialHour = time.hour,
        initialMinute = time.minute,
        is24Hour = DateFormat.is24HourFormat(LocalContext.current),
    )
    TimePickerDialog(
        onDismissRequest = onDismiss,
        title = { TimePickerDialogDefaults.Title(displayMode = TimePickerDisplayMode.Picker) },
        confirmButton = {
            TextButton(onClick = { onConfirm(LocalTime.of(state.hour, state.minute)) }) {
                Text(stringResource(R.string.settings_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) }
        },
    ) {
        TimePicker(state = state)
    }
}
