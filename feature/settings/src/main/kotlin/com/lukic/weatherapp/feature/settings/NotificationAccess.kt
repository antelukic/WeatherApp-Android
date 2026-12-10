package com.lukic.weatherapp.feature.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.lukic.weatherapp.core.model.settings.NotificationType
import com.lukic.weatherapp.core.notifications.channelId

/** What the system allows for notifications; read again whenever the screen resumes. */
internal data class NotificationAccess(
    /** Notifications are about the user's position, so they can't be turned on without location access. */
    val locationGranted: Boolean,
    /** The app may post notifications (on Android 13+, the notification permission is granted). */
    val notificationsEnabled: Boolean,
    /** Types the user blocked in the system settings while the app's notifications are allowed. */
    val blockedTypes: Set<NotificationType> = emptySet(),
)

/** Whether [type] is blocked on its own; while all notifications are blocked, that's shown once for all. */
internal fun NotificationAccess.isOnlyBlocked(type: NotificationType) = notificationsEnabled && type in blockedTypes

internal fun Context.notificationAccess() = NotificationAccess(
    // Only approximate location is declared in the manifest, so it's the only one that can be granted.
    locationGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED,
    notificationsEnabled = NotificationManagerCompat.from(this).areNotificationsEnabled(),
    blockedTypes = NotificationType.entries.filterTo(mutableSetOf()) { type ->
        // A channel the app hasn't created yet can't have been blocked.
        NotificationManagerCompat.from(this).getNotificationChannelCompat(type.channelId)?.importance ==
            NotificationManagerCompat.IMPORTANCE_NONE
    },
)

/** The system page where the user can allow or block the app's notifications, or only those of [type]. */
internal fun Context.notificationSettingsIntent(type: NotificationType? = null): Intent = if (type == null) {
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
} else {
    Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        .putExtra(Settings.EXTRA_CHANNEL_ID, type.channelId)
}
