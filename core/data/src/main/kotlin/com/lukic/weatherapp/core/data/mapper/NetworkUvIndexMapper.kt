package com.lukic.weatherapp.core.data.mapper

import com.lukic.weatherapp.core.network.model.NetworkUvIndex
import java.time.Duration
import java.time.Instant
import java.time.format.DateTimeParseException
import kotlin.math.roundToInt

/**
 * The UV index at [instant], to one decimal. The provider gives one reading per hour, so the value is blended
 * between the readings before and after [instant] (at 12:30 it's halfway between 12:00 and 13:00), instead of
 * staying at the hour's start value. Outside the readings it's the nearest one; readings without a valid time
 * are skipped, and with none left it's the current hour's reading.
 */
internal fun NetworkUvIndex.valueAt(instant: Instant): Double {
    val readings = (listOf(now) + forecast)
        .mapNotNull { reading -> reading.time?.toInstantOrNull()?.let { time -> TimedUv(time, reading.uvi) } }
        .sortedBy(TimedUv::time)
    val next = readings.indexOfFirst { it.time > instant }
    val uvi = when {
        readings.isEmpty() -> now.uvi
        next == -1 -> readings.last().uvi
        next == 0 -> readings.first().uvi
        else -> blend(from = readings[next - 1], to = readings[next], at = instant)
    }
    return (uvi.coerceAtLeast(0.0) * TENTHS).roundToInt() / TENTHS
}

private class TimedUv(val time: Instant, val uvi: Double)

private fun blend(from: TimedUv, to: TimedUv, at: Instant): Double {
    val fraction =
        Duration.between(from.time, at).toMillis().toDouble() / Duration.between(from.time, to.time).toMillis()
    return from.uvi + (to.uvi - from.uvi) * fraction
}

private fun String.toInstantOrNull(): Instant? = try {
    Instant.parse(this)
} catch (_: DateTimeParseException) {
    null
}

/** Rounds to one decimal, as shown. */
private const val TENTHS = 10.0
