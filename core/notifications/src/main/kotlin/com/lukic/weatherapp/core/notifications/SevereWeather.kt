package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import com.lukic.weatherapp.core.model.notification.SevereWeatherType
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import java.time.Duration
import java.time.Instant

/** One severe weather event to announce: its type, when it starts and its key number. */
internal data class SevereWeatherEvent(
    val type: SevereWeatherType,
    val startsAt: Instant,
    /** The end of its last forecast step (each step covers the 3 hours from its time). */
    val endsAt: Instant,
    /** For thunderstorms and heavy rain or snow: the chance at the start, in percent (0–100). */
    val chance: Int,
    /** For strong wind: the strongest gusts during the event. */
    val gust: Speed,
)

/** "Thunderstorm in [place]: from 15:00, 70% chance", or several [events] in one notification. */
internal data class SevereWeatherAlert(val place: String, val events: List<SevereWeatherEvent>) {
    /** When the last of its events is over; the notification is removed then. */
    val endsAt: Instant get() = events.maxOf { it.endsAt }
}

/** The result of one severe weather check. */
internal data class SevereWeatherCheck(
    /** What to announce, or `null` for nothing. */
    val alert: SevereWeatherAlert? = null,
    /** The severe weather to remember from now on; `null` forgets it. */
    val announced: AnnouncedSevereWeather? = null,
)

/**
 * Checks the forecast steps in the 12 hours after [now] for severe weather that wasn't announced yet.
 *
 * An event is a run of consecutive steps with the same type; each is announced once, at any time of day. A step
 * without the type ends its event, so a later run is a new event. Severe weather more than 10 km from the
 * [announced] position is all new. New events of several types arrive in one alert, earliest first.
 */
internal fun checkSevereWeather(
    place: String,
    coordinates: Coordinates,
    forecast: Forecast,
    now: Instant,
    announced: AnnouncedSevereWeather?,
): SevereWeatherCheck {
    val steps = forecast.hourly.filter { it.time > now && it.time <= now + LOOK_AHEAD }
    val known = announced?.takeIf { it.coordinates.distanceTo(coordinates).kilometers <= SAME_PLACE_KM }?.until
    val newEvents = mutableListOf<SevereWeatherEvent>()
    val until = buildMap {
        SevereWeatherType.entries.forEach { type ->
            val run = steps.firstRun(type) ?: return@forEach
            val end = run.last().time
            val announcedUntil = known?.get(type)
            if (announcedUntil != null && run.first().continues(announcedUntil)) {
                put(type, maxOf(announcedUntil, end))
            } else {
                newEvents += run.asEvent(type)
                put(type, end)
            }
        }
    }
    return SevereWeatherCheck(
        alert = newEvents.takeIf { it.isNotEmpty() }
            ?.let { events -> SevereWeatherAlert(place, events.sortedBy { it.startsAt }) },
        announced = until.takeIf { it.isNotEmpty() }?.let { AnnouncedSevereWeather(it, coordinates) },
    )
}

/** Whether [type] is forecast in this step. */
internal fun HourlyForecast.has(type: SevereWeatherType): Boolean = when (type) {
    SevereWeatherType.Thunderstorm -> condition == WeatherCondition.Thunderstorm && isLikely()

    SevereWeatherType.HeavyRain -> isHeavyPrecipitation && condition == WeatherCondition.Rain && isLikely()

    SevereWeatherType.HeavySnow ->
        isHeavyPrecipitation && condition == WeatherCondition.Snow && isLikely()

    SevereWeatherType.StrongWind -> strongestWind().metersPerSecond >= STRONG_GUST.metersPerSecond
}

private fun HourlyForecast.isLikely() = precipitationChance >= MIN_CHANCE

/** The gusts, or the average wind when no gusts are given (gusts are never weaker). */
private fun HourlyForecast.strongestWind(): Speed = maxOf(windGust ?: windSpeed, windSpeed) { a, b ->
    a.metersPerSecond.compareTo(b.metersPerSecond)
}

/** The first run of consecutive steps with [type], or `null` if none has it. */
private fun List<HourlyForecast>.firstRun(type: SevereWeatherType): List<HourlyForecast>? {
    val start = indexOfFirst { it.has(type) }
    if (start < 0) return null
    return drop(start).takeWhile { it.has(type) }
}

/**
 * Whether an event starting at this step continues the one announced up to [announcedUntil]: it starts no later
 * than the step after it. Each check sees 12 hours ahead, so an event that runs on past what one check saw is still
 * recognized by a check that runs hours late; a run after a step without the type is a new event.
 */
private fun HourlyForecast.continues(announcedUntil: Instant) = time <= announcedUntil + FORECAST_STEP

private fun List<HourlyForecast>.asEvent(type: SevereWeatherType) = SevereWeatherEvent(
    type = type,
    startsAt = first().time,
    endsAt = last().time + FORECAST_STEP,
    chance = first().precipitationChance,
    gust = map { it.strongestWind() }.maxBy { it.metersPerSecond },
)

private const val MIN_CHANCE = 50

/** About 75 km/h: gusts that break branches and move loose objects (Beaufort 9, a strong gale). */
private val STRONG_GUST = Speed(75.0 / 3.6)

private val LOOK_AHEAD: Duration = Duration.ofHours(12)

/** The provider's forecast steps are 3 hours apart. */
private val FORECAST_STEP: Duration = Duration.ofHours(3)

/** Severe weather farther than this from the announced position is at another place. */
private const val SAME_PLACE_KM = 10.0
