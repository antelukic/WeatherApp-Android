package com.lukic.weatherapp.feature.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** What the system allows for notifications; read again whenever the screen resumes. */
internal data class NotificationAccess(
    /** Notifications are about the user's position, so they can't be turned on without location access. */
    val locationGranted: Boolean,
    /** The app may post notifications (on Android 13+, the notification permission is granted). */
    val notificationsEnabled: Boolean,
)

internal fun Context.notificationAccess() = NotificationAccess(
    // Only approximate location is declared in the manifest, so it's the only one that can be granted.
    locationGranted = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED,
    notificationsEnabled = NotificationManagerCompat.from(this).areNotificationsEnabled(),
)

/** The system page where the user can allow or block the app's notifications. */
internal fun Context.appNotificationSettingsIntent(): Intent =
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
