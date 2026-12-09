package com.lukic.weatherapp.core.model.units

/** The user's [chosen] units next to the units the [device] suggests, as shown in settings. */
data class UnitSettings(val chosen: ChosenUnits, val device: UnitPreferences) {
    /** The units values are displayed in: the chosen ones, and the device's where none was chosen. */
    val effective: UnitPreferences
        get() = UnitPreferences(
            temperature = chosen.temperature ?: device.temperature,
            speed = chosen.speed ?: device.speed,
            distance = chosen.distance ?: device.distance,
            pressure = chosen.pressure ?: device.pressure,
        )
}
