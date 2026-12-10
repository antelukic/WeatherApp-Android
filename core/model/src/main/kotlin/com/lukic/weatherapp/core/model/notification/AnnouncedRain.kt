package com.lukic.weatherapp.core.model.notification

import com.lukic.weatherapp.core.model.location.Coordinates
import java.time.Instant

/** A rain spell the rain-soon notification already announced (or deliberately skipped, e.g. at night). */
data class AnnouncedRain(
    /** The spell's last rainy forecast step. */
    val until: Instant,
    /** Where it was forecast; rain at another place is a new spell. */
    val coordinates: Coordinates,
)
