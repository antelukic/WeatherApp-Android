package com.lukic.weatherapp.feature.settings

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * The notification switches. Without location access they're disabled with a note; while notifications are
 * blocked and the user wants one ([showBlocked]), a note links to the system settings.
 */
@Composable
internal fun NotificationsSection(
    settings: NotificationSettings,
    access: NotificationAccess,
    showBlocked: Boolean,
    onMorningSummaryChange: (Boolean) -> Unit,
    onTimeClick: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
) {
    val enabled = access.locationGranted
    Column {
        SectionHeader(stringResource(R.string.settings_notifications))
        when {
            !access.locationGranted -> SectionNote(stringResource(R.string.settings_notifications_need_location))

            showBlocked -> Column {
                SectionNote(stringResource(R.string.settings_notifications_blocked))
                TextButton(
                    onClick = onOpenNotificationSettings,
                    modifier = Modifier.padding(horizontal = WeatherTheme.dimensions.spacing.small),
                ) {
                    Text(stringResource(R.string.settings_notifications_open_settings))
                }
            }
        }
        ListItem(
            checked = settings.morningSummary,
            onCheckedChange = onMorningSummaryChange,
            enabled = enabled,
            supportingContent = { Text(stringResource(R.string.settings_morning_summary_description)) },
            trailingContent = { Switch(checked = settings.morningSummary, onCheckedChange = null, enabled = enabled) },
        ) {
            Text(stringResource(R.string.settings_morning_summary))
        }
        ListItem(
            onClick = onTimeClick,
            enabled = enabled && settings.morningSummary,
            supportingContent = { Text(formatTime(settings.morningSummaryTime)) },
        ) {
            Text(stringResource(R.string.settings_morning_summary_time))
        }
    }
}

@Composable
private fun SectionNote(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = WeatherTheme.dimensions.spacing.large),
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
