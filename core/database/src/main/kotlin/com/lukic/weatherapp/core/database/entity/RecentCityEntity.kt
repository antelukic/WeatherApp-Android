package com.lukic.weatherapp.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates

/** A city the user picked from search, keyed by `Coordinates.cacheKey` so it is stored once. */
@Entity(tableName = "recent_city")
data class RecentCityEntity(
    @PrimaryKey val locationKey: String,
    val name: String,
    val state: String?,
    val countryCode: String?,
    val latitude: Double,
    val longitude: Double,
    val pickedAtEpochMillis: Long,
)

fun RecentCityEntity.asExternalModel() = City(
    name = name,
    state = state,
    countryCode = countryCode,
    coordinates = Coordinates(latitude = latitude, longitude = longitude),
)

fun City.asEntity(pickedAtEpochMillis: Long) = RecentCityEntity(
    locationKey = coordinates.cacheKey,
    name = name,
    state = state,
    countryCode = countryCode,
    latitude = coordinates.latitude,
    longitude = coordinates.longitude,
    pickedAtEpochMillis = pickedAtEpochMillis,
)
