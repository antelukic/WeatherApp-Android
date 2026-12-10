package com.lukic.weatherapp.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** currentuvindex.com `GET /api/v1/uvi` response: the reading for the current hour and the hours after it. */
@Serializable
data class NetworkUvIndex(
    @SerialName("now") val now: NetworkUvReading,
    @SerialName("forecast") val forecast: List<NetworkUvReading> = emptyList(),
)

/** The UV index at the start of an hour; [time] is ISO-8601 in UTC, e.g. "2026-12-10T19:00:00Z". */
@Serializable
data class NetworkUvReading(@SerialName("time") val time: String? = null, @SerialName("uvi") val uvi: Double)
