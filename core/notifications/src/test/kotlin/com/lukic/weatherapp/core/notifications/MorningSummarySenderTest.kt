package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.domain.repository.LocationRepository
import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.domain.usecase.HasLocationPermissionUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveLastKnownLocationUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitPreferencesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveWeatherUseCase
import com.lukic.weatherapp.core.domain.usecase.RefreshWeatherUseCase
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.Forecast
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import java.time.Clock
import java.time.ZoneOffset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class MorningSummarySenderTest {

    private val zagreb = Coordinates(45.81, 15.98)
    private val now = MorningSummaryTestData.current.observedAt

    private val locationRepository = mockk<LocationRepository> {
        every { hasLocationPermission() } returns true
        every { lastKnownLocation } returns MutableStateFlow(zagreb)
    }
    private val weatherRepository = mockk<WeatherRepository> {
        coEvery { refreshWeather(zagreb, force = false) } returns DataResult.Success(Unit)
        every { observeCurrentWeather(zagreb) } returns flowOf(MorningSummaryTestData.current)
        every { observeForecast(zagreb) } returns
            flowOf(Forecast(hourly = emptyList(), daily = emptyList(), utcOffset = ZoneOffset.ofHours(1)))
    }
    private val unitRepository = mockk<UnitPreferencesRepository> {
        every { unitPreferences } returns flowOf(UnitPreferences.Metric.copy(temperature = TemperatureUnit.Fahrenheit))
    }
    private val notifier = mockk<WeatherNotifier> {
        every { canNotify(NotificationChannels.MORNING_SUMMARY) } returns true
        every { postMorningSummary(any(), any()) } just runs
    }

    private val sender = MorningSummarySender(
        weatherSource = NotificationWeatherSource(
            hasLocationPermission = HasLocationPermissionUseCase(locationRepository),
            observeLastKnownLocation = ObserveLastKnownLocationUseCase(locationRepository),
            refreshWeather = RefreshWeatherUseCase(weatherRepository),
            observeWeather = ObserveWeatherUseCase(weatherRepository),
            notifier = notifier,
        ),
        observeUnitPreferences = ObserveUnitPreferencesUseCase(unitRepository),
        notifier = notifier,
        clock = Clock.fixed(now, ZoneOffset.UTC),
    )

    @Test
    fun `posts today's summary for the last position in the user's temperature unit`() = runTest {
        assertEquals(SendResult.Sent, sender.send())

        val current = MorningSummaryTestData.current
        val expected = MorningSummary(
            place = "Zagreb",
            temperature = current.temperature,
            condition = current.condition,
            low = current.temperature,
            high = current.temperature,
            precipitationChance = 0,
        )
        verify(exactly = 1) { notifier.postMorningSummary(expected, TemperatureUnit.Fahrenheit) }
    }

    @Test
    fun `a failed download is reported for a retry and nothing is posted`() = runTest {
        coEvery { weatherRepository.refreshWeather(zagreb, force = false) } returns
            DataResult.Failure(NetworkError.NoInternet)

        assertEquals(SendResult.Failed, sender.send())
        verify(exactly = 0) { notifier.postMorningSummary(any(), any()) }
    }

    @Test
    fun `nothing is downloaded or posted without location access, notifications or a position`() = runTest {
        every { locationRepository.hasLocationPermission() } returns false
        assertEquals(SendResult.Skipped, sender.send())

        every { locationRepository.hasLocationPermission() } returns true
        every { notifier.canNotify(NotificationChannels.MORNING_SUMMARY) } returns false
        assertEquals(SendResult.Skipped, sender.send())

        every { notifier.canNotify(NotificationChannels.MORNING_SUMMARY) } returns true
        every { locationRepository.lastKnownLocation } returns MutableStateFlow(null)
        assertEquals(SendResult.Skipped, sender.send())

        coVerify(exactly = 0) { weatherRepository.refreshWeather(any(), any()) }
        verify(exactly = 0) { notifier.postMorningSummary(any(), any()) }
    }
}
