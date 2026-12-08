package com.lukic.weatherapp.core.data.forecast

import com.lukic.weatherapp.core.model.weather.DailyForecast
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneOffset
import kotlin.math.abs

/** How far ahead the hourly forecast reaches. */
private val HOURLY_WINDOW: Duration = Duration.ofHours(24)

/** How many days the daily forecast shows. */
private const val DAILY_DAYS = 4

/** The provider's step count for a whole day (24 hours in 3-hour steps). */
private const val STEPS_PER_FULL_DAY = 8

private val MIDDAY: LocalTime = LocalTime.NOON

/**
 * Builds the displayed forecast from the provider's 3-hour [steps], relative to [now]:
 * - hourly: the steps within the next [HOURLY_WINDOW];
 * - daily: the next [DAILY_DAYS] days (location time, starting tomorrow) that the steps cover completely,
 *   so a partly covered first or last day never shows a misleading high/low.
 */
internal fun forecastFrom(steps: List<HourlyForecast>, utcOffset: ZoneOffset, now: Instant): Forecast {
    val sorted = steps.sortedBy(HourlyForecast::time)
    val today = now.atOffset(utcOffset).toLocalDate()
    return Forecast(
        hourly = sorted.filter { it.time > now && it.time <= now + HOURLY_WINDOW },
        daily = sorted
            .groupBy { it.time.atOffset(utcOffset).toLocalDate() }
            .filter { (date, daySteps) -> date > today && daySteps.size >= STEPS_PER_FULL_DAY }
            .map { (date, daySteps) ->
                DailyForecast(
                    date = date,
                    high = daySteps.maxBy { it.temperature.kelvin }.temperature,
                    low = daySteps.minBy { it.temperature.kelvin }.temperature,
                    condition = daySteps.closestTo(MIDDAY, utcOffset).condition,
                    precipitationChance = daySteps.maxOf(HourlyForecast::precipitationChance),
                )
            }
            .take(DAILY_DAYS),
        utcOffset = utcOffset,
    )
}

private fun List<HourlyForecast>.closestTo(time: LocalTime, utcOffset: ZoneOffset): HourlyForecast = minBy { step ->
    abs(Duration.between(time, step.time.atOffset(utcOffset).toLocalTime()).toMinutes())
}
