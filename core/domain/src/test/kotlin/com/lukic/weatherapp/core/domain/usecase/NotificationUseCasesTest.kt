package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.LocationRepository
import com.lukic.weatherapp.core.domain.repository.NotificationSettingsRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationUseCasesTest {

    private val settingsRepository = mockk<NotificationSettingsRepository>()
    private val locationRepository = mockk<LocationRepository>()

    @Test
    fun `observe notification settings returns the repository flow from a single read`() {
        val settings = flowOf(NotificationSettings(morningSummary = true))
        every { settingsRepository.notificationSettings } returns settings

        assertSame(settings, ObserveNotificationSettingsUseCase(settingsRepository)())

        verify(exactly = 1) { settingsRepository.notificationSettings }
        confirmVerified(settingsRepository)
    }

    @Test
    fun `update notification settings passes the transform to the repository once`() = runTest {
        val transform: (NotificationSettings) -> NotificationSettings = { it.copy(morningSummary = true) }
        coEvery { settingsRepository.updateNotificationSettings(transform) } just runs

        UpdateNotificationSettingsUseCase(settingsRepository)(transform)

        coVerify(exactly = 1) { settingsRepository.updateNotificationSettings(transform) }
        confirmVerified(settingsRepository)
    }

    @Test
    fun `observe last known location returns the repository flow from a single read`() {
        val location = flowOf(Coordinates(45.81, 15.98))
        every { locationRepository.lastKnownLocation } returns location

        assertSame(location, ObserveLastKnownLocationUseCase(locationRepository)())

        verify(exactly = 1) { locationRepository.lastKnownLocation }
        confirmVerified(locationRepository)
    }

    @Test
    fun `has location permission asks the repository once`() {
        every { locationRepository.hasLocationPermission() } returns true

        assertTrue(HasLocationPermissionUseCase(locationRepository)())

        verify(exactly = 1) { locationRepository.hasLocationPermission() }
        confirmVerified(locationRepository)
    }
}
