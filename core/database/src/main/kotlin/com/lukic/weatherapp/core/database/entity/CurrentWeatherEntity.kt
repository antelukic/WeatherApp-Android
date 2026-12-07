package com.lukic.weatherapp.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.units.Distance
import com.lukic.weatherapp.core.model.units.Pressure
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.UvIndex
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Instant
import java.time.ZoneOffset

/** Cached current conditions, keyed by [Coordinates.cacheKey]. Values are stored in SI units. */
@Entity(tableName = "current_weather")
data class CurrentWeatherEntity(
    @PrimaryKey val locationKey: String,
    val locationName: String,
    val countryCode: String?,
    val latitude: Double,
    val longitude: Double,
    val condition: WeatherCondition,
    val isDay: Boolean,
    val temperatureKelvin: Double,
    val feelsLikeKelvin: Double,
    val minTemperatureKelvin: Double,
    val maxTemperatureKelvin: Double,
    val humidity: Int,
    val pressureHectopascals: Double,
    val visibilityMeters: Double?,
    val windSpeedMetersPerSecond: Double,
    val uvIndex: Double?,
    val observedAtEpochSeconds: Long,
    val utcOffsetSeconds: Int,
    val fetchedAtEpochMillis: Long,
)

fun CurrentWeatherEntity.asExternalModel() = CurrentWeather(
    locationName = locationName,
    countryCode = countryCode,
    coordinates = Coordinates(latitude = latitude, longitude = longitude),
    condition = condition,
    isDay = isDay,
    temperature = Temperature(temperatureKelvin),
    feelsLike = Temperature(feelsLikeKelvin),
    minTemperature = Temperature(minTemperatureKelvin),
    maxTemperature = Temperature(maxTemperatureKelvin),
    humidity = humidity,
    pressure = Pressure(pressureHectopascals),
    visibility = visibilityMeters?.let(::Distance),
    windSpeed = Speed(windSpeedMetersPerSecond),
    uvIndex = uvIndex?.let(::UvIndex),
    observedAt = Instant.ofEpochSecond(observedAtEpochSeconds),
    utcOffset = ZoneOffset.ofTotalSeconds(utcOffsetSeconds),
    fetchedAt = Instant.ofEpochMilli(fetchedAtEpochMillis),
)

/** Stores [this] under [locationKey], the key of the coordinates that were requested. */
fun CurrentWeather.asEntity(locationKey: String) = CurrentWeatherEntity(
    locationKey = locationKey,
    locationName = locationName,
    countryCode = countryCode,
    latitude = coordinates.latitude,
    longitude = coordinates.longitude,
    condition = condition,
    isDay = isDay,
    temperatureKelvin = temperature.kelvin,
    feelsLikeKelvin = feelsLike.kelvin,
    minTemperatureKelvin = minTemperature.kelvin,
    maxTemperatureKelvin = maxTemperature.kelvin,
    humidity = humidity,
    pressureHectopascals = pressure.hectopascals,
    visibilityMeters = visibility?.meters,
    windSpeedMetersPerSecond = windSpeed.metersPerSecond,
    uvIndex = uvIndex?.value,
    observedAtEpochSeconds = observedAt.epochSecond,
    utcOffsetSeconds = utcOffset.totalSeconds,
    fetchedAtEpochMillis = fetchedAt.toEpochMilli(),
)
