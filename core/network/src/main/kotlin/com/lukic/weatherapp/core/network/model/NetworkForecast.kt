package com.lukic.weatherapp.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** OpenWeatherMap `GET /data/2.5/forecast` response: about 5 days in 3-hour steps (standard units). */
@Serializable
data class NetworkForecast(
    @SerialName("list") val entries: List<NetworkForecastEntry>,
    @SerialName("city") val city: NetworkForecastCity,
)

@Serializable
data class NetworkForecastEntry(
    @SerialName("dt") val timeEpochSeconds: Long,
    @SerialName("main") val main: NetworkForecastMain,
    @SerialName("weather") val conditions: List<NetworkCondition>,
    /** Probability of precipitation, 0.0–1.0. */
    @SerialName("pop") val precipitationProbability: Double = 0.0,
    @SerialName("wind") val wind: NetworkWind? = null,
    @SerialName("sys") val sys: NetworkForecastSys? = null,
)

@Serializable
data class NetworkForecastMain(@SerialName("temp") val temperature: Double)

@Serializable
data class NetworkForecastSys(
    /** Part of day: "d" or "n". */
    @SerialName("pod") val partOfDay: String? = null,
)

@Serializable
data class NetworkForecastCity(@SerialName("timezone") val utcOffsetSeconds: Int)
