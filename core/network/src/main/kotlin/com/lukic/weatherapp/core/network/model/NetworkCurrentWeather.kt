package com.lukic.weatherapp.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** OpenWeatherMap `GET /data/2.5/weather` response (standard units: Kelvin, m/s, hPa, m). */
@Serializable
data class NetworkCurrentWeather(
    @SerialName("coord") val coordinates: NetworkCoordinates,
    @SerialName("weather") val conditions: List<NetworkCondition>,
    @SerialName("main") val main: NetworkMain,
    @SerialName("visibility") val visibility: Int? = null,
    @SerialName("wind") val wind: NetworkWind,
    @SerialName("dt") val observedAtEpochSeconds: Long,
    @SerialName("sys") val sys: NetworkSys,
    @SerialName("timezone") val utcOffsetSeconds: Int,
    @SerialName("name") val name: String,
)

@Serializable
data class NetworkCoordinates(@SerialName("lat") val latitude: Double, @SerialName("lon") val longitude: Double)

@Serializable
data class NetworkCondition(
    /** OpenWeatherMap condition code, see https://openweathermap.org/weather-conditions. */
    @SerialName("id") val id: Int,
    /** Icon code such as "10d"; the suffix tells day ("d") from night ("n"). */
    @SerialName("icon") val icon: String,
)

@Serializable
data class NetworkMain(
    @SerialName("temp") val temperature: Double,
    @SerialName("feels_like") val feelsLike: Double,
    @SerialName("pressure") val pressure: Double,
    @SerialName("humidity") val humidity: Int,
)

@Serializable
data class NetworkWind(
    /** Metres per second. */
    @SerialName("speed") val speed: Double,
    /** Metres per second; only given when there are gusts. */
    @SerialName("gust") val gust: Double? = null,
)

@Serializable
data class NetworkSys(
    @SerialName("country") val country: String? = null,
    @SerialName("sunrise") val sunriseEpochSeconds: Long? = null,
    @SerialName("sunset") val sunsetEpochSeconds: Long? = null,
)
