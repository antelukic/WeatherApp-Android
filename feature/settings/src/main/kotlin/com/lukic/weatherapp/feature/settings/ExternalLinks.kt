package com.lukic.weatherapp.feature.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.compose.ui.platform.UriHandler

/** Opens [uri] in the browser; does nothing when no app can open it (e.g. browsers disabled). */
internal fun UriHandler.openUriIfPossible(uri: String) {
    try {
        openUri(uri)
    } catch (e: IllegalArgumentException) {
        Log.w(LOG_TAG, "No app can open $uri", e)
    }
}

/** Opens [intent]; does nothing when no app handles it (e.g. a trimmed-down system settings app). */
internal fun Context.startActivityIfPossible(intent: Intent) {
    try {
        startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Log.w(LOG_TAG, "No app can open ${intent.action}", e)
    }
}

private const val LOG_TAG = "Settings"
