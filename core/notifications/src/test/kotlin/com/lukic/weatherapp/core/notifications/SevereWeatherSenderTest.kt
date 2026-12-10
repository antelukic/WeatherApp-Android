package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.domain.repository.LocationRepository
import com.lukic.weatherapp.core.domain.repository.NotificationHistoryRepository
import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.domain.usecase.HasLocationPermissionUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveAnnouncedSevereWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveLastKnownLocationUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitPreferencesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.RefreshWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.SetAnnouncedSevereWeatherUseCase
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import com.lukic.weatherapp.core.model.notification.SevereWeatherType
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.HourlyForecast
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import io.mockk.coEvery
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SevereWeatherSenderTest {

    private val zagreb = Coordinates(45.81, 15.98)
    private val now = Instant.parse("2026-12-10T11:00:00Z")
    private val stormAtThree = HourlyForecast(
        time = Instant.parse("2026-12-10T14:00:00Z"),
        temperature = MorningSummaryTestData.celsius(12.0),
        condition = WeatherCondition.Thunderstorm,
        isDay = true,
        precipitationChance = 70,
        isHeavyPrecipitation = false,
        windSpeed = Speed(5.0),
        windGust = Speed(9.0),
    )

    private val locationRepository = mockk<LocationRepository> {
        every { hasLocationPermission() } returns true
        every { lastKnownLocation } returns MutableStateFlow(zagreb)
    }
    private val weatherRepository = mockk<WeatherRepository> {
        coEvery { refreshWeather(zagreb, force = false) } returns DataResult.Success(Unit)
        every { observeCurrentWeather(zagreb) } returns flowOf(MorningSummaryTestData.current)
        every { observeForecast(zagreb) } returns
            flowOf(Forecast(hourly = listOf(stormAtThree), daily = emptyList(), utcOffset = ZoneOffset.ofHours(1)))
    }
    private val unitRepository = mockk<UnitPreferencesRepository> {
        every { unitPreferences } returns flowOf(UnitPreferences.Metric.copy(speed = SpeedUnit.Knots))
    }
    private val history = object : NotificationHistoryRepository {
        override val announcedRain = MutableStateFlow<AnnouncedRain?>(null)

        override suspend fun setAnnouncedRain(rain: AnnouncedRain?) {
            announcedRain.value = rain
        }

        override val announcedSevereWeather = MutableStateFlow<AnnouncedSevereWeather?>(null)

        override suspend fun setAnnouncedSevereWeather(severe: AnnouncedSevereWeather?) {
            announcedSevereWeather.value = severe
        }
    }
    private val notifier = mockk<WeatherNotifier> {
        every { canNotify(NotificationChannels.SEVERE_WEATHER) } returns true
        every { postSevereWeather(any(), any(), any()) } just runs
    }

    private val sender = SevereWeatherSender(
        weatherSource = NotificationWeatherSource(
            hasLocationPermission = HasLocationPermissionUseCase(locationRepository),
            observeLastKnownLocation = ObserveLastKnownLocationUseCase(locationRepository),
            refreshWeather = RefreshWeatherUseCase(weatherRepository),
            observeWeather = ObserveWeatherUseCase(weatherRepository),
            notifier = notifier,
        ),
        observeAnnouncedSevereWeather = ObserveAnnouncedSevereWeatherUseCase(history),
        setAnnouncedSevereWeather = SetAnnouncedSevereWeatherUseCase(history),
        observeUnitPreferences = ObserveUnitPreferencesUseCase(unitRepository),
        notifier = notifier,
        clock = Clock.fixed(now, ZoneOffset.UTC),
    )

    @Test
    fun `a storm in the next 12 hours is announced once in the user's speed unit, and remembered`() = runTest {
        assertEquals(SendResult.Sent, sender.send())
        assertEquals(SendResult.Skipped, sender.send())

        verify(exactly = 1) {
            notifier.postSevereWeather(
                SevereWeatherAlert(
                    place = "Zagreb",
                    events = listOf(
                        SevereWeatherEvent(
                            type = SevereWeatherType.Thunderstorm,
                            startsAt = stormAtThree.time,
                            endsAt = Instant.parse("2026-12-10T17:00:00Z"),
                            chance = 70,
                            gust = Speed(9.0),
                        ),
                    ),
                ),
                SpeedUnit.Knots,
                now,
            )
        }
        assertEquals(
            AnnouncedSevereWeather(mapOf(SevereWeatherType.Thunderstorm to stormAtThree.time), zagreb),
            history.announcedSevereWeather.value,
        )
    }

    @Test
    fun `a failed download is reported for a retry and nothing is posted`() = runTest {
        coEvery { weatherRepository.refreshWeather(zagreb, force = false) } returns
            DataResult.Failure(NetworkError.NoInternet)

        assertEquals(SendResult.Failed, sender.send())
        verify(exactly = 0) { notifier.postSevereWeather(any(), any(), any()) }
    }

    @Test
    fun `nothing is downloaded or posted while the severe weather channel is blocked`() = runTest {
        every { notifier.canNotify(NotificationChannels.SEVERE_WEATHER) } returns false

        assertEquals(SendResult.Skipped, sender.send())
        verify(exactly = 0) { notifier.postSevereWeather(any(), any(), any()) }
    }
}
