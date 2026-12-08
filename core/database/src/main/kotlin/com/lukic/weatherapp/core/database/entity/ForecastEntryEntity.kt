package com.lukic.weatherapp.core.database.entity

import androidx.room.Entity
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Instant
import java.time.ZoneOffset

/** One cached 3-hour forecast step for the location with [locationKey] (see `Coordinates.cacheKey`). */
@Entity(tableName = "forecast_entry", primaryKeys = ["locationKey", "timeEpochSeconds"])
data class ForecastEntryEntity(
    val locationKey: String,
    val timeEpochSeconds: Long,
    val temperatureKelvin: Double,
    val condition: WeatherCondition,
    val isDay: Boolean,
    val precipitationChance: Int,
    val utcOffsetSeconds: Int,
    val fetchedAtEpochMillis: Long,
)

fun ForecastEntryEntity.asExternalModel() = HourlyForecast(
    time = Instant.ofEpochSecond(timeEpochSeconds),
    temperature = Temperature(temperatureKelvin),
    condition = condition,
    isDay = isDay,
    precipitationChance = precipitationChance,
)

/** Stores [this] under [locationKey], together with the location's [utcOffset] and when it was [fetchedAt]. */
fun HourlyForecast.asEntity(locationKey: String, utcOffset: ZoneOffset, fetchedAt: Instant) = ForecastEntryEntity(
    locationKey = locationKey,
    timeEpochSeconds = time.epochSecond,
    temperatureKelvin = temperature.kelvin,
    condition = condition,
    isDay = isDay,
    precipitationChance = precipitationChance,
    utcOffsetSeconds = utcOffset.totalSeconds,
    fetchedAtEpochMillis = fetchedAt.toEpochMilli(),
)
