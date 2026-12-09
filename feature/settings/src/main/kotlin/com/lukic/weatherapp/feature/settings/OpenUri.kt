package com.lukic.weatherapp.feature.settings

import android.util.Log
import androidx.compose.ui.platform.UriHandler

/** Opens [uri] in the browser; does nothing when no app can open it (e.g. browsers disabled). */
internal fun UriHandler.openUriIfPossible(uri: String) {
    try {
        openUri(uri)
    } catch (e: IllegalArgumentException) {
        Log.w("Settings", "No app can open $uri", e)
    }
}
