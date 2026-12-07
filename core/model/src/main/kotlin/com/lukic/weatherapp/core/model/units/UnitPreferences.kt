package com.lukic.weatherapp.core.model.units

/** The units the user wants values displayed in. */
data class UnitPreferences(
    val temperature: TemperatureUnit,
    val speed: SpeedUnit,
    val distance: DistanceUnit,
    val pressure: PressureUnit,
) {
    companion object {
        val Metric = UnitPreferences(
            temperature = TemperatureUnit.Celsius,
            speed = SpeedUnit.KilometersPerHour,
            distance = DistanceUnit.Kilometers,
            pressure = PressureUnit.Hectopascals,
        )
    }
}
