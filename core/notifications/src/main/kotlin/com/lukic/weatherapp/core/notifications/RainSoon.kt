package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId

/** What falls, as the rain-soon notification names it. */
internal enum class Precipitation { Rain, Snow, Sleet }

/** "Rain soon in [place]: rain likely from [startsAt], [chance]% chance". */
internal data class RainSoonAlert(
    val place: String,
    val precipitation: Precipitation,
    val startsAt: Instant,
    /** Chance of precipitation in percent (0–100). */
    val chance: Int,
)

/** The result of one rain-soon check. */
internal data class RainSoonCheck(
    /** What to announce, or `null` for nothing. */
    val alert: RainSoonAlert? = null,
    /** The rain spell to remember from now on; `null` forgets it. */
    val announced: AnnouncedRain? = null,
)

/**
 * Checks whether the next forecast step after [now] brings rain or snow that wasn't announced yet.
 *
 * A rain spell is a run of rainy steps; it's announced once. A dry next step ends it, so the next rainy step after
 * that is a new spell. Rain at more than 10 km from the [announced] spell is a new spell too.
 *
 * Nothing is announced between 22:00 and 7:00 in [zone]. Rain that starts in that time isn't announced in the
 * morning either (it's remembered as if announced); rain that starts after 7:00 is left for the morning checks.
 */
@Suppress("LongParameterList") // Each value is a separate input to the decision.
internal fun checkRainSoon(
    place: String,
    coordinates: Coordinates,
    forecast: Forecast,
    now: Instant,
    zone: ZoneId,
    announced: AnnouncedRain?,
): RainSoonCheck {
    val spell = forecast.hourly.filter { it.time > now }.takeWhile { it.isRainy() }
    // A dry next step: any announced spell is over.
    val start = spell.firstOrNull() ?: return RainSoonCheck()
    val remembered = AnnouncedRain(until = spell.last().time, coordinates = coordinates)
    return when {
        announced != null && announced.isContinuedBy(coordinates, now) ->
            RainSoonCheck(announced = remembered.copy(until = maxOf(announced.until, remembered.until)))

        isQuietTime(now.atZone(zone).toLocalTime()) ->
            RainSoonCheck(announced = remembered.takeIf { isQuietTime(start.time.atZone(zone).toLocalTime()) })

        else -> RainSoonCheck(
            alert = RainSoonAlert(
                place = place,
                precipitation = start.condition.precipitation(),
                startsAt = start.time,
                chance = start.precipitationChance,
            ),
            announced = remembered,
        )
    }
}

/**
 * Whether rain in the next step at [coordinates] is still this spell. No dry step was seen since it was announced
 * (that would have forgotten it); a check that ran late may have missed steps, which then count as rainy.
 */
private fun AnnouncedRain.isContinuedBy(coordinates: Coordinates, now: Instant) =
    until >= now - MISSED_CHECKS_GRACE && this.coordinates.distanceTo(coordinates).kilometers <= SAME_PLACE_KM

private fun HourlyForecast.isRainy() = condition in RAINY_CONDITIONS && precipitationChance >= MIN_CHANCE

private fun WeatherCondition.precipitation() = when (this) {
    WeatherCondition.Snow -> Precipitation.Snow
    WeatherCondition.Sleet -> Precipitation.Sleet
    else -> Precipitation.Rain
}

/** 22:00 to 7:00. */
internal fun isQuietTime(time: LocalTime) = time !in QUIET_UNTIL..<QUIET_FROM

private val RAINY_CONDITIONS = setOf(
    WeatherCondition.Drizzle,
    WeatherCondition.Rain,
    WeatherCondition.Thunderstorm,
    WeatherCondition.Snow,
    WeatherCondition.Sleet,
)

private const val MIN_CHANCE = 50

/**
 * How long after its last rainy step an announced spell can still continue: checks run every 3 hours but can be
 * held back, e.g. while the phone sleeps, and the steps they missed are no longer in the forecast.
 */
private val MISSED_CHECKS_GRACE: Duration = Duration.ofHours(6)

/** Rain farther than this from the announced spell is at another place. */
private const val SAME_PLACE_KM = 10.0

private val QUIET_FROM: LocalTime = LocalTime.of(22, 0)
private val QUIET_UNTIL: LocalTime = LocalTime.of(7, 0)
