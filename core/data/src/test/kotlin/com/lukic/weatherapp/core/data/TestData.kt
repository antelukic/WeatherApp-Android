package com.lukic.weatherapp.core.data

import com.lukic.weatherapp.core.network.model.NetworkCondition
import com.lukic.weatherapp.core.network.model.NetworkCoordinates
import com.lukic.weatherapp.core.network.model.NetworkCurrentWeather
import com.lukic.weatherapp.core.network.model.NetworkMain
import com.lukic.weatherapp.core.network.model.NetworkSys
import com.lukic.weatherapp.core.network.model.NetworkWind

internal fun networkCurrentWeather(
    conditionId: Int = 800,
    icon: String = "01d",
    observedAt: Long = 1_781_517_600,
    sunrise: Long? = 1_781_493_000,
    sunset: Long? = 1_781_548_000,
    country: String? = "HR",
    visibility: Int? = 10_000,
) = NetworkCurrentWeather(
    coordinates = NetworkCoordinates(latitude = 43.51, longitude = 16.44),
    conditions = listOf(NetworkCondition(id = conditionId, icon = icon)),
    main = NetworkMain(
        temperature = 294.15,
        feelsLike = 293.15,
        minTemperature = 289.15,
        maxTemperature = 297.15,
        pressure = 1013.0,
        humidity = 64,
    ),
    visibility = visibility,
    wind = NetworkWind(speed = 4.0),
    observedAtEpochSeconds = observedAt,
    sys = NetworkSys(country = country, sunriseEpochSeconds = sunrise, sunsetEpochSeconds = sunset),
    utcOffsetSeconds = 7200,
    name = "Split",
)
