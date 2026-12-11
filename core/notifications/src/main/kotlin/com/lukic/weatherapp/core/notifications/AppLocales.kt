package com.lukic.weatherapp.core.notifications

import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import androidx.core.os.ConfigurationCompat
import androidx.core.os.LocaleListCompat
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * The app's languages now and after every change: the phone's language, or on Android 13+ the one picked for the
 * app in system settings. The app keeps running through a change, so whatever it handed the system in words (such
 * as notification channel names) has to be handed over again. Collect it with the application context.
 */
internal fun Context.appLocales(): Flow<LocaleListCompat> = callbackFlow {
    val callbacks = object : ComponentCallbacks {
        override fun onConfigurationChanged(newConfig: Configuration) {
            trySend(ConfigurationCompat.getLocales(newConfig))
        }

        @Deprecated("Deprecated in Android")
        override fun onLowMemory() = Unit
    }
    registerComponentCallbacks(callbacks)
    // After registering, so no change is missed in between (and the first value means it's listening).
    trySend(ConfigurationCompat.getLocales(resources.configuration))
    awaitClose { unregisterComponentCallbacks(callbacks) }
}.distinctUntilChanged()
