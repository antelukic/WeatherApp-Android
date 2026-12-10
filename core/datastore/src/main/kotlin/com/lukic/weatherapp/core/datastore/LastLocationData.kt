package com.lukic.weatherapp.core.datastore

import com.lukic.weatherapp.core.model.location.Coordinates
import kotlinx.serialization.Serializable

/** The device position the app last got, or none yet. */
@Serializable
internal data class LastLocationData(val latitude: Double? = null, val longitude: Double? = null)

/** `null` until a position is stored, or if the file was only partly written. */
internal fun LastLocationData.coordinates(): Coordinates? =
    if (latitude != null && longitude != null) Coordinates(latitude = latitude, longitude = longitude) else null

/** Stores [LastLocationData] as JSON. */
internal val LastLocationSerializer = JsonSerializer(LastLocationData.serializer(), defaultValue = LastLocationData())
