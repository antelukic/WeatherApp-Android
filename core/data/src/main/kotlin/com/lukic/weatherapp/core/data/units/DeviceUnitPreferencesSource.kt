package com.lukic.weatherapp.core.data.units

import com.lukic.weatherapp.core.model.units.UnitPreferences
import kotlinx.coroutines.flow.Flow

/** The units the device's language and region suggest. */
internal interface DeviceUnitPreferencesSource {
    /** Re-emits when the user changes language or region. */
    val unitPreferences: Flow<UnitPreferences>
}
