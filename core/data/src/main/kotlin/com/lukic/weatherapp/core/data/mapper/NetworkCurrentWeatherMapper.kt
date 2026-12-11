package com.lukic.weatherapp.core.data.mapper

import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.units.Distance
import com.lukic.weatherapp.core.model.units.Pressure
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.Temperature
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.UvIndex
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import com.lukic.weatherapp.core.network.model.NetworkCurrentWeather
import java.time.Instant
import java.time.ZoneOffset

/** [placeName] replaces the provider's name for the place, which is often a nearby station or neighbourhood. */
internal fun NetworkCurrentWeather.asExternalModel(
    uvIndex: Double?,
    fetchedAt: Instant,
    placeName: String? = null,
): CurrentWeather {
    val condition = conditions.firstOrNull()
    return CurrentWeather(
        locationName = placeName?.takeIf(String::isNotBlank) ?: name,
        countryCode = sys.country?.takeIf(String::isNotBlank),
        coordinates = Coordinates(latitude = coordinates.latitude, longitude = coordinates.longitude),
        condition = condition?.id?.let(::openWeatherCondition) ?: WeatherCondition.Unknown,
        isDay = isDaytime(iconCode = condition?.icon),
        temperature = Temperature(main.temperature),
        feelsLike = Temperature(main.feelsLike),
        humidity = main.humidity,
        pressure = Pressure(main.pressure),
        visibility = visibility?.let { Distance(it.toDouble()) },
        windSpeed = Speed(wind.speed),
        uvIndex = uvIndex?.let(::UvIndex),
        observedAt = Instant.ofEpochSecond(observedAtEpochSeconds),
        utcOffset = ZoneOffset.ofTotalSeconds(utcOffsetSeconds),
        fetchedAt = fetchedAt,
    )
}

/** Day/night from sunrise and sunset; falls back to the icon suffix ("d"/"n") near the poles. */
private fun NetworkCurrentWeather.isDaytime(iconCode: String?): Boolean {
    // Missing or 0 when the sun doesn't rise or set that day (polar day or night).
    val sunrise = sys.sunriseEpochSeconds?.takeIf { it != 0L }
    val sunset = sys.sunsetEpochSeconds?.takeIf { it != 0L }
    return if (sunrise != null &&
        sunset != null
    ) {
        observedAtEpochSeconds in sunrise until sunset
    } else {
        isDayIcon(iconCode)
    }
}

/** Whether an OpenWeatherMap icon code ("10d" or "10n") is a daytime one; daytime when there is no icon. */
internal fun isDayIcon(iconCode: String?): Boolean = iconCode?.endsWith(NIGHT_ICON_SUFFIX) != true

/** Maps an OpenWeatherMap condition code (https://openweathermap.org/weather-conditions). */
@Suppress("MagicNumber")
internal fun openWeatherCondition(id: Int): WeatherCondition = when (id) {
    in 200..299 -> WeatherCondition.Thunderstorm
    in 300..399 -> WeatherCondition.Drizzle
    511 -> WeatherCondition.Sleet
    in 500..599 -> WeatherCondition.Rain
    in 611..616 -> WeatherCondition.Sleet
    in 600..699 -> WeatherCondition.Snow
    701, 741 -> WeatherCondition.Fog
    771 -> WeatherCondition.Squall
    781 -> WeatherCondition.Tornado
    in 700..799 -> WeatherCondition.Haze
    800 -> WeatherCondition.Clear
    801, 802 -> WeatherCondition.PartlyCloudy
    803, 804 -> WeatherCondition.Cloudy
    else -> WeatherCondition.Unknown
}

private const val NIGHT_ICON_SUFFIX = "n"
