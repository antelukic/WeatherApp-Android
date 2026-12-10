package com.lukic.weatherapp.core.model.notification

import com.lukic.weatherapp.core.model.location.Coordinates
import java.time.Instant

/** The kinds of severe weather the severe weather notification announces. */
enum class SevereWeatherType { Thunderstorm, HeavyRain, HeavySnow, StrongWind }

/** Severe weather the notification already announced, per type. */
data class AnnouncedSevereWeather(
    /** For each announced type, the event's last forecast step with it. */
    val until: Map<SevereWeatherType, Instant>,
    /** Where it was forecast; severe weather at another place is new. */
    val coordinates: Coordinates,
)
