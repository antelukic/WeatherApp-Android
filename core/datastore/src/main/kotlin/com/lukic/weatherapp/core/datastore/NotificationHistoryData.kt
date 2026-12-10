package com.lukic.weatherapp.core.datastore

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import com.lukic.weatherapp.core.model.notification.SevereWeatherType
import java.time.Instant
import kotlinx.serialization.Serializable

/** What the weather notifications already announced, so the same event isn't announced twice. */
@Serializable
internal data class NotificationHistoryData(
    /** Epoch milliseconds of the last rainy forecast step of the rain spell already announced. */
    val rainAlertedUntil: Long? = null,
    val rainLatitude: Double? = null,
    val rainLongitude: Double? = null,
    /** Per severe weather type id, epoch milliseconds of the announced event's last step with it. */
    val severeUntil: Map<String, Long> = emptyMap(),
    val severeLatitude: Double? = null,
    val severeLongitude: Double? = null,
)

/** `null` if no spell is remembered, or if the file was only partly written. */
internal fun NotificationHistoryData.announcedRain(): AnnouncedRain? =
    if (rainAlertedUntil != null && rainLatitude != null && rainLongitude != null) {
        AnnouncedRain(Instant.ofEpochMilli(rainAlertedUntil), Coordinates(rainLatitude, rainLongitude))
    } else {
        null
    }

internal fun NotificationHistoryData.withAnnouncedRain(rain: AnnouncedRain?) = copy(
    rainAlertedUntil = rain?.until?.toEpochMilli(),
    rainLatitude = rain?.coordinates?.latitude,
    rainLongitude = rain?.coordinates?.longitude,
)

/** `null` if nothing is remembered, or if the file was only partly written. Unknown type ids are dropped. */
internal fun NotificationHistoryData.announcedSevereWeather(): AnnouncedSevereWeather? {
    val until = severeUntil.entries
        .mapNotNull { (id, time) -> SevereWeatherType.entries.firstOrNull { it.id == id }?.let { it to time } }
        .associate { (type, time) -> type to Instant.ofEpochMilli(time) }
    return if (until.isNotEmpty() && severeLatitude != null && severeLongitude != null) {
        AnnouncedSevereWeather(until, Coordinates(severeLatitude, severeLongitude))
    } else {
        null
    }
}

internal fun NotificationHistoryData.withAnnouncedSevereWeather(severe: AnnouncedSevereWeather?) = copy(
    severeUntil = severe?.until.orEmpty().entries.associate { (type, time) -> type.id to time.toEpochMilli() },
    severeLatitude = severe?.coordinates?.latitude,
    severeLongitude = severe?.coordinates?.longitude,
)

/** Fixed ids, so renaming a type can't lose what was announced. */
private val SevereWeatherType.id
    get() = when (this) {
        SevereWeatherType.Thunderstorm -> "thunderstorm"
        SevereWeatherType.HeavyRain -> "heavy_rain"
        SevereWeatherType.HeavySnow -> "heavy_snow"
        SevereWeatherType.StrongWind -> "strong_wind"
    }

/** Stores [NotificationHistoryData] as JSON. */
internal val NotificationHistorySerializer =
    JsonSerializer(NotificationHistoryData.serializer(), defaultValue = NotificationHistoryData())
