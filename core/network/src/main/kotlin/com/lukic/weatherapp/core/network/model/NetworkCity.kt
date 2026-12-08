package com.lukic.weatherapp.core.network.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** One OpenWeatherMap `GET /geo/1.0/direct` result. */
@Serializable
data class NetworkCity(
    @SerialName("name") val name: String,
    /** The name in other languages, keyed by ISO 639 language code ("hr" → "Beč"). */
    @SerialName("local_names") val localNames: Map<String, String> = emptyMap(),
    @SerialName("lat") val latitude: Double,
    @SerialName("lon") val longitude: Double,
    @SerialName("country") val country: String? = null,
    /** State or region, where the provider has one (e.g. "Virginia"). */
    @SerialName("state") val state: String? = null,
)
