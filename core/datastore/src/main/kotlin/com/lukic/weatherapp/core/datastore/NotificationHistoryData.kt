package com.lukic.weatherapp.core.datastore

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import java.time.Instant
import kotlinx.serialization.Serializable

/** What the weather notifications already announced, so the same event isn't announced twice. */
@Serializable
internal data class NotificationHistoryData(
    /** Epoch milliseconds of the last rainy forecast step of the rain spell already announced. */
    val rainAlertedUntil: Long? = null,
    val rainLatitude: Double? = null,
    val rainLongitude: Double? = null,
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

/** Stores [NotificationHistoryData] as JSON. */
internal val NotificationHistorySerializer =
    JsonSerializer(NotificationHistoryData.serializer(), defaultValue = NotificationHistoryData())
