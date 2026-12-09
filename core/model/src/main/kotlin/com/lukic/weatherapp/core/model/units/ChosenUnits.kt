package com.lukic.weatherapp.core.model.units

/** The units the user picked in settings; `null` means that unit follows the device's language and region. */
data class ChosenUnits(
    val temperature: TemperatureUnit? = null,
    val speed: SpeedUnit? = null,
    val distance: DistanceUnit? = null,
    val pressure: PressureUnit? = null,
)
