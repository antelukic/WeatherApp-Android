package com.lukic.weatherapp.core.notifications

import com.lukic.weatherapp.core.domain.repository.NotificationSettingsRepository
import com.lukic.weatherapp.core.domain.usecase.ObserveNotificationSettingsUseCase
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import io.mockk.clearMocks
import io.mockk.mockk
import io.mockk.verify
import java.time.LocalTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class) // UnconfinedTestDispatcher
class NotificationSchedulingImplTest {

    private val settings = MutableStateFlow(NotificationSettings())
    private val morningSummaryScheduler = mockk<MorningSummaryScheduler>(relaxed = true)
    private val rainSoonScheduler = mockk<RainSoonScheduler>(relaxed = true)

    private val scheduling = NotificationSchedulingImpl(
        context = mockk(),
        observeNotificationSettings = ObserveNotificationSettingsUseCase(
            object : NotificationSettingsRepository {
                override val notificationSettings = settings

                override suspend fun updateNotificationSettings(
                    transform: (NotificationSettings) -> NotificationSettings,
                ) {
                    settings.value = transform(settings.value)
                }
            },
        ),
        morningSummaryScheduler = morningSummaryScheduler,
        rainSoonScheduler = rainSoonScheduler,
    )

    @Test
    fun `rain soon checks start when turned on and stop when turned off`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { scheduling.followRainSoon() }
        verify(exactly = 1) { rainSoonScheduler.cancel() }

        settings.value = settings.value.copy(rainSoon = true)
        verify(exactly = 1) { rainSoonScheduler.ensureScheduled() }

        settings.value = settings.value.copy(rainSoon = false)
        verify(exactly = 2) { rainSoonScheduler.cancel() }
    }

    @Test
    fun `rain soon follows only its own switch`() = runTest {
        settings.value = NotificationSettings(rainSoon = true)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { scheduling.followRainSoon() }
        clearMocks(rainSoonScheduler)

        settings.value = settings.value.copy(morningSummary = true, morningSummaryTime = LocalTime.of(6, 0))

        verify(exactly = 0) { rainSoonScheduler.ensureScheduled() }
        verify(exactly = 0) { rainSoonScheduler.cancel() }
    }

    @Test
    fun `the morning summary keeps a pending run at start, and replaces it when the user changes the time`() = runTest {
        settings.value = NotificationSettings(morningSummary = true)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { scheduling.followMorningSummary() }
        verify(exactly = 1) { morningSummaryScheduler.ensureScheduled(LocalTime.of(7, 0)) }

        settings.value = settings.value.copy(morningSummaryTime = LocalTime.of(6, 30))
        verify(exactly = 1) { morningSummaryScheduler.schedule(LocalTime.of(6, 30)) }

        settings.value = settings.value.copy(rainSoon = true)
        verify(exactly = 0) { morningSummaryScheduler.cancel() }

        settings.value = settings.value.copy(morningSummary = false)
        verify(exactly = 1) { morningSummaryScheduler.cancel() }
    }
}
