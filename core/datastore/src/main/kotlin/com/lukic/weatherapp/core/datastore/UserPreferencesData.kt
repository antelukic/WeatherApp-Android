package com.lukic.weatherapp.core.datastore

import com.lukic.weatherapp.core.model.settings.NotificationSettings
import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.core.model.units.ChosenUnits
import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import java.time.LocalTime
import kotlinx.serialization.Serializable

/**
 * The user's settings. Choices are stored as fixed ids rather than enum names, so renaming an enum value can't
 * break saved settings; `null` (or an id this version doesn't know, e.g. from a newer version's backup)
 * follows the device.
 */
@Serializable
internal data class UserPreferencesData(
    val temperatureUnit: String? = null,
    val speedUnit: String? = null,
    val distanceUnit: String? = null,
    val pressureUnit: String? = null,
    val themeMode: String? = null,
    val morningSummary: Boolean = false,
    /** Minutes after midnight; `null` (or an invalid value) is the default time. */
    val morningSummaryMinuteOfDay: Int? = null,
    val rainSoon: Boolean = false,
    val severeWeather: Boolean = false,
)

internal fun UserPreferencesData.chosenUnits() = ChosenUnits(
    temperature = TemperatureUnit.entries.firstOrNull { it.id == temperatureUnit },
    speed = SpeedUnit.entries.firstOrNull { it.id == speedUnit },
    distance = DistanceUnit.entries.firstOrNull { it.id == distanceUnit },
    pressure = PressureUnit.entries.firstOrNull { it.id == pressureUnit },
)

/** Stores [units]. Ids this version doesn't know are dropped, so what the user sees in settings is what is stored. */
internal fun UserPreferencesData.withChosenUnits(units: ChosenUnits) = copy(
    temperatureUnit = units.temperature?.id,
    speedUnit = units.speed?.id,
    distanceUnit = units.distance?.id,
    pressureUnit = units.pressure?.id,
)

internal fun UserPreferencesData.chosenThemeMode() =
    ThemeMode.entries.firstOrNull { it.id == themeMode } ?: ThemeMode.System

internal fun UserPreferencesData.withThemeMode(mode: ThemeMode) = copy(themeMode = mode.id)

internal fun UserPreferencesData.notificationSettings() = NotificationSettings(
    morningSummary = morningSummary,
    morningSummaryTime = morningSummaryMinuteOfDay
        ?.takeIf { it in 0 until MINUTES_PER_DAY }
        ?.let { LocalTime.of(it / MINUTES_PER_HOUR, it % MINUTES_PER_HOUR) }
        ?: NotificationSettings.DEFAULT_MORNING_SUMMARY_TIME,
    rainSoon = rainSoon,
    severeWeather = severeWeather,
)

internal fun UserPreferencesData.withNotificationSettings(settings: NotificationSettings) = copy(
    morningSummary = settings.morningSummary,
    morningSummaryMinuteOfDay = settings.morningSummaryTime.let { it.hour * MINUTES_PER_HOUR + it.minute },
    rainSoon = settings.rainSoon,
    severeWeather = settings.severeWeather,
)

private const val MINUTES_PER_HOUR = 60
private const val MINUTES_PER_DAY = 24 * MINUTES_PER_HOUR

private val ThemeMode.id
    get() = when (this) {
        ThemeMode.System -> "system"
        ThemeMode.Light -> "light"
        ThemeMode.Dark -> "dark"
    }

private val TemperatureUnit.id
    get() = when (this) {
        TemperatureUnit.Celsius -> "celsius"
        TemperatureUnit.Fahrenheit -> "fahrenheit"
    }

private val SpeedUnit.id
    get() = when (this) {
        SpeedUnit.KilometersPerHour -> "km_h"
        SpeedUnit.MilesPerHour -> "mph"
        SpeedUnit.MetersPerSecond -> "m_s"
        SpeedUnit.Knots -> "knots"
    }

private val DistanceUnit.id
    get() = when (this) {
        DistanceUnit.Kilometers -> "km"
        DistanceUnit.Miles -> "mi"
    }

private val PressureUnit.id
    get() = when (this) {
        PressureUnit.Hectopascals -> "hpa"
        PressureUnit.InchesOfMercury -> "in_hg"
        PressureUnit.MillimetersOfMercury -> "mm_hg"
    }

/** Stores [UserPreferencesData] as JSON. */
internal val UserPreferencesSerializer =
    JsonSerializer(UserPreferencesData.serializer(), defaultValue = UserPreferencesData())
