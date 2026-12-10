package com.lukic.weatherapp.core.data.mapper

import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import com.lukic.weatherapp.core.network.model.NetworkForecast
import com.lukic.weatherapp.core.network.model.NetworkForecastEntry
import java.time.Instant
import java.time.ZoneOffset
import kotlin.math.roundToInt

internal val NetworkForecast.utcOffset: ZoneOffset
    get() = ZoneOffset.ofTotalSeconds(city.utcOffsetSeconds)

internal fun NetworkForecast.asHourlyForecasts(): List<HourlyForecast> = entries.map { it.asExternalModel() }

private fun NetworkForecastEntry.asExternalModel(): HourlyForecast {
    val condition = conditions.firstOrNull()
    return HourlyForecast(
        time = Instant.ofEpochSecond(timeEpochSeconds),
        temperature = Temperature(main.temperature),
        condition = condition?.id?.let(::openWeatherCondition) ?: WeatherCondition.Unknown,
        // The part-of-day flag ("d"/"n") is authoritative; the icon suffix is the fallback.
        isDay = sys?.partOfDay?.let { it == DAY } ?: isDayIcon(condition?.icon),
        precipitationChance = (precipitationProbability * PERCENT).roundToInt().coerceIn(0, PERCENT),
        isHeavyPrecipitation = condition?.id in HEAVY_PRECIPITATION_CODES,
        windSpeed = Speed(wind?.speed ?: 0.0),
        windGust = wind?.gust?.let(::Speed),
    )
}

/**
 * OpenWeatherMap's heavy rain and snow: heavy intensity, very heavy and extreme rain (502–504), heavy intensity
 * shower rain (522), heavy snow (602) and heavy shower snow (622). Thunderstorms are a condition of their own.
 */
private val HEAVY_PRECIPITATION_CODES = setOf(502, 503, 504, 522, 602, 622)

private const val PERCENT = 100
private const val DAY = "d"
