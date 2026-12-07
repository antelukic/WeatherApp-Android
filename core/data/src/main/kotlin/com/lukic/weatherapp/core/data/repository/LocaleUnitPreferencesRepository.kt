package com.lukic.weatherapp.core.data.repository

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.core.text.util.LocalePreferences
import com.lukic.weatherapp.core.data.units.unitPreferencesFor
import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.model.units.UnitPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged

/** Units derived from the device locale; re-emits when the user changes language or region. */
internal class LocaleUnitPreferencesRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : UnitPreferencesRepository {

    override val unitPreferences: Flow<UnitPreferences> = callbackFlow {
        trySend(currentPreferences())
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                trySend(currentPreferences())
            }
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(Intent.ACTION_LOCALE_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        awaitClose { context.unregisterReceiver(receiver) }
    }.conflate().distinctUntilChanged()

    private fun currentPreferences(): UnitPreferences = unitPreferencesFor(
        countryCode = Locale.getDefault(Locale.Category.FORMAT).country,
        prefersFahrenheit = LocalePreferences.getTemperatureUnit() == LocalePreferences.TemperatureUnit.FAHRENHEIT,
    )
}
