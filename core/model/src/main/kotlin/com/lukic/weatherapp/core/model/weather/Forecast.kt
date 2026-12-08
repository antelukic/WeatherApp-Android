package com.lukic.weatherapp.core.model.weather

import com.lukic.weatherapp.core.model.units.Temperature
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** The forecast for a location, ready to display. */
data class Forecast(
    /** The coming hours, in the provider's 3-hour steps. */
    val hourly: List<HourlyForecast>,
    /** The coming full days, starting tomorrow (location time). */
    val daily: List<DailyForecast>,
    /** UTC offset of the location, used to render local times and dates. */
    val utcOffset: ZoneOffset,
)

/** The forecast for one point in time. */
data class HourlyForecast(
    val time: Instant,
    val temperature: Temperature,
    val condition: WeatherCondition,
    val isDay: Boolean,
    /** Chance of precipitation in percent (0–100). */
    val precipitationChance: Int,
)

/** The forecast for one calendar day at the location. */
data class DailyForecast(
    val date: LocalDate,
    val high: Temperature,
    val low: Temperature,
    /** The condition around midday. */
    val condition: WeatherCondition,
    /** Highest chance of precipitation during the day, in percent (0–100). */
    val precipitationChance: Int,
)
