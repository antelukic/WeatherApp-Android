package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Instant

/** What the morning summary says: the weather now and the rest of today at the user's position. */
internal data class MorningSummary(
    val place: String,
    val temperature: Temperature,
    val condition: WeatherCondition,
    val low: Temperature,
    val high: Temperature,
    /** Highest chance of precipitation for the rest of today, in percent (0–100). */
    val precipitationChance: Int,
)

/**
 * Today's summary at [now]. The forecast's daily list starts tomorrow, so today's range comes from the current
 * temperature and the 3-hour steps still ahead today (in the location's time).
 */
internal fun morningSummary(current: CurrentWeather, forecast: Forecast, now: Instant): MorningSummary {
    val today = now.atOffset(current.utcOffset).toLocalDate()
    val stepsLeftToday = forecast.hourly.filter {
        it.time > now &&
            it.time.atOffset(current.utcOffset).toLocalDate() == today
    }
    val temperatures = listOf(current.temperature) + stepsLeftToday.map { it.temperature }
    return MorningSummary(
        place = current.locationName,
        temperature = current.temperature,
        condition = current.condition,
        low = temperatures.minBy { it.kelvin },
        high = temperatures.maxBy { it.kelvin },
        precipitationChance = stepsLeftToday.maxOfOrNull { it.precipitationChance } ?: 0,
    )
}
