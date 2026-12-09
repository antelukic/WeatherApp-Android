package com.lukic.weatherapp.feature.settings

import com.lukic.weatherapp.core.model.units.ChosenUnits
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.units.UnitSettings

internal object SettingsPreviewData {
    /** Wind and pressure chosen, temperature and distance following the device. */
    val units = UnitSettings(
        chosen = ChosenUnits(speed = SpeedUnit.Knots, pressure = PressureUnit.MillimetersOfMercury),
        device = UnitPreferences.Metric,
    )
}
