package com.lukic.weatherapp.core.model.weather

import com.lukic.weatherapp.core.model.units.Temperature
import java.time.Instant

/** The lowest and highest temperature over a stretch of time. */
data class TemperatureRange(val low: Temperature, val high: Temperature)

/** The forecast steps after [now] that are still today, in the location's time. */
fun Forecast.stepsLeftToday(now: Instant): List<HourlyForecast> {
    val today = now.atOffset(utcOffset).toLocalDate()
    return hourly.filter { it.time > now && it.time.atOffset(utcOffset).toLocalDate() == today }
}

/**
 * Today's range at [now]. The forecast's daily list starts tomorrow, so it comes from the current temperature and the
 * forecast steps still ahead today (in the location's time).
 */
fun todayTemperatureRange(current: CurrentWeather, forecast: Forecast, now: Instant): TemperatureRange {
    val temperatures = listOf(current.temperature) + forecast.stepsLeftToday(now).map { it.temperature }
    return TemperatureRange(low = temperatures.minBy { it.kelvin }, high = temperatures.maxBy { it.kelvin })
}
