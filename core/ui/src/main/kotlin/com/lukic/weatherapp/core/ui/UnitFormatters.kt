package com.lukic.weatherapp.core.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.lukic.weatherapp.core.model.units.Distance
import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.Pressure
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import java.text.NumberFormat
import kotlin.math.roundToInt

/** "21°" — the compact form used for headline temperatures. */
@Composable
fun Temperature.formatDegrees(unit: TemperatureUnit): String =
    stringResource(R.string.unit_degrees, valueIn(unit).roundToInt())

/** "21°C" / "70°F". */
@Composable
fun Temperature.format(unit: TemperatureUnit): String = stringResource(
    when (unit) {
        TemperatureUnit.Celsius -> R.string.unit_celsius
        TemperatureUnit.Fahrenheit -> R.string.unit_fahrenheit
    },
    valueIn(unit).roundToInt(),
)

/** "12 km/h" / "7 mph" / "3 m/s" / "6 kn". */
@Composable
fun Speed.format(unit: SpeedUnit): String = stringResource(unit.formatRes, valueIn(unit).roundToInt())

/** The format of a speed in this unit, taking the rounded value, e.g. "%1$d km/h"; also for use outside Compose. */
@get:StringRes
val SpeedUnit.formatRes: Int
    get() = when (this) {
        SpeedUnit.KilometersPerHour -> R.string.unit_kilometers_per_hour
        SpeedUnit.MilesPerHour -> R.string.unit_miles_per_hour
        SpeedUnit.MetersPerSecond -> R.string.unit_meters_per_second
        SpeedUnit.Knots -> R.string.unit_knots
    }

/** "10 km" / "6.2 mi" — at most one decimal, localized. */
@Composable
fun Distance.format(unit: DistanceUnit): String {
    val number = NumberFormat.getNumberInstance().apply { maximumFractionDigits = 1 }.format(valueIn(unit))
    return stringResource(
        when (unit) {
            DistanceUnit.Kilometers -> R.string.unit_kilometers
            DistanceUnit.Miles -> R.string.unit_miles
        },
        number,
    )
}

/** "1013 hPa" / "29.92 inHg" / "760 mmHg". */
@Composable
fun Pressure.format(unit: PressureUnit): String = when (unit) {
    PressureUnit.Hectopascals -> stringResource(R.string.unit_hectopascals, hectopascals.roundToInt())

    PressureUnit.InchesOfMercury -> stringResource(R.string.unit_inches_of_mercury, inchesOfMercury)

    PressureUnit.MillimetersOfMercury ->
        stringResource(R.string.unit_millimeters_of_mercury, millimetersOfMercury.roundToInt())
}

/** "64%". */
@Composable
fun formatPercent(percent: Int): String = stringResource(R.string.unit_percent, percent)
