package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.domain.repository.LocationRepository
import com.lukic.weatherapp.core.domain.repository.NotificationHistoryRepository
import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.domain.usecase.HasLocationPermissionUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveAnnouncedRainUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveLastKnownLocationUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.RefreshWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.SetAnnouncedRainUseCase
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.units.Speed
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
import java.util.TimeZone
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RainSoonSenderTest {

    private val zagreb = Coordinates(45.81, 15.98)

    /** 12:00 in Zagreb. */
    private val now = Instant.parse("2026-12-10T11:00:00Z")
    private val rainAtThree = HourlyForecast(
        time = Instant.parse("2026-12-10T14:00:00Z"),
        temperature = MorningSummaryTestData.celsius(5.0),
        condition = WeatherCondition.Rain,
        isDay = true,
        precipitationChance = 70,
        isHeavyPrecipitation = false,
        windSpeed = Speed(3.0),
        windGust = null,
    )

    private val locationRepository = mockk<LocationRepository> {
        every { hasLocationPermission() } returns true
        every { lastKnownLocation } returns MutableStateFlow(zagreb)
    }
    private val weatherRepository = mockk<WeatherRepository> {
        coEvery { refreshWeather(zagreb, force = false) } returns DataResult.Success(Unit)
        every { observeCurrentWeather(zagreb) } returns flowOf(MorningSummaryTestData.current)
        every { observeForecast(zagreb) } returns
            flowOf(Forecast(hourly = listOf(rainAtThree), daily = emptyList(), utcOffset = ZoneOffset.ofHours(1)))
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
        every { canNotify(NotificationChannels.RAIN_SOON) } returns true
        every { postRainSoon(any()) } just runs
    }

    private val sender = RainSoonSender(
        weatherSource = NotificationWeatherSource(
            hasLocationPermission = HasLocationPermissionUseCase(locationRepository),
            observeLastKnownLocation = ObserveLastKnownLocationUseCase(locationRepository),
            refreshWeather = RefreshWeatherUseCase(weatherRepository),
            observeWeather = ObserveWeatherUseCase(weatherRepository),
            notifier = notifier,
        ),
        observeAnnouncedRain = ObserveAnnouncedRainUseCase(history),
        setAnnouncedRain = SetAnnouncedRainUseCase(history),
        notifier = notifier,
        clock = Clock.fixed(now, ZoneOffset.UTC),
    )

    // Quiet hours follow the phone's time zone.
    private val defaultTimeZone = TimeZone.getDefault()

    @Before
    fun setTimeZone() = TimeZone.setDefault(TimeZone.getTimeZone("Europe/Zagreb"))

    @After
    fun restoreTimeZone() = TimeZone.setDefault(defaultTimeZone)

    @Test
    fun `rain in the next step is announced once and remembered`() = runTest {
        assertEquals(SendResult.Sent, sender.send())
        assertEquals(SendResult.Skipped, sender.send())

        verify(exactly = 1) {
            notifier.postRainSoon(RainSoonAlert("Zagreb", Precipitation.Rain, rainAtThree.time, 70))
        }
        assertEquals(AnnouncedRain(rainAtThree.time, zagreb), history.announcedRain.value)
    }

    @Test
    fun `a failed download is reported for a retry and nothing is posted`() = runTest {
        coEvery { weatherRepository.refreshWeather(zagreb, force = false) } returns
            DataResult.Failure(NetworkError.NoInternet)

        assertEquals(SendResult.Failed, sender.send())
        verify(exactly = 0) { notifier.postRainSoon(any()) }
    }

    @Test
    fun `nothing is downloaded or posted while the rain soon channel is blocked`() = runTest {
        every { notifier.canNotify(NotificationChannels.RAIN_SOON) } returns false

        assertEquals(SendResult.Skipped, sender.send())
        verify(exactly = 0) { notifier.postRainSoon(any()) }
    }
}
