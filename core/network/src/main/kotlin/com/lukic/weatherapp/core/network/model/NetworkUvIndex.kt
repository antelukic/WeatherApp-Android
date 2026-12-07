package com.lukic.weatherapp.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** currentuvindex.com `GET /api/v1/uvi` response. */
@Serializable
data class NetworkUvIndex(@SerialName("now") val now: NetworkUvReading)

@Serializable
data class NetworkUvReading(@SerialName("uvi") val uvi: Double)
