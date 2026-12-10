package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import com.lukic.weatherapp.core.model.weather.stepsLeftToday
import com.lukic.weatherapp.core.model.weather.todayTemperatureRange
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

/** Today's summary at [now]: the weather now and the rest of today (see [todayTemperatureRange]). */
internal fun morningSummary(current: CurrentWeather, forecast: Forecast, now: Instant): MorningSummary {
    val range = todayTemperatureRange(current, forecast, now)
    return MorningSummary(
        place = current.locationName,
        temperature = current.temperature,
        condition = current.condition,
        low = range.low,
        high = range.high,
        precipitationChance = forecast.stepsLeftToday(now).maxOfOrNull { it.precipitationChance } ?: 0,
    )
}
