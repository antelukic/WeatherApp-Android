package com.lukic.weatherapp.feature.settings

import com.lukic.weatherapp.core.domain.repository.NotificationSettingsRepository
import com.lukic.weatherapp.core.domain.repository.ThemeRepository
import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.domain.usecase.ObserveNotificationSettingsUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveSavedCitiesUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveThemeModeUseCase
import com.lukic.weatherapp.core.domain.usecase.ObserveUnitSettingsUseCase
import com.lukic.weatherapp.core.domain.usecase.SetThemeModeUseCase
import com.lukic.weatherapp.core.domain.usecase.UpdateChosenUnitsUseCase
import com.lukic.weatherapp.core.domain.usecase.UpdateNotificationSettingsUseCase
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import com.lukic.weatherapp.core.model.settings.NotificationType
import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.core.model.units.ChosenUnits
import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.units.UnitSettings
import com.lukic.weatherapp.core.testing.FakeSavedCityRepository
import com.lukic.weatherapp.core.testing.MainDispatcherRule
import com.lukic.weatherapp.feature.settings.savedcities.SavedCitiesPreviewData
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeUnitPreferencesRepository()
    private val themeRepository = FakeThemeRepository()
    private val savedCityRepository = FakeSavedCityRepository()
    private val notificationSettingsRepository = FakeNotificationSettingsRepository()

    // Created inside each test, after MainDispatcherRule installed the test Main dispatcher.
    private fun viewModel() = SettingsViewModel(
        observeSavedCities = ObserveSavedCitiesUseCase(savedCityRepository),
        observeThemeMode = ObserveThemeModeUseCase(themeRepository),
        observeUnitSettings = ObserveUnitSettingsUseCase(repository),
        observeNotificationSettings = ObserveNotificationSettingsUseCase(notificationSettingsRepository),
        setThemeMode = SetThemeModeUseCase(themeRepository),
        updateChosenUnits = UpdateChosenUnitsUseCase(repository),
        updateNotificationSettings = UpdateNotificationSettingsUseCase(notificationSettingsRepository),
        appVersion = "1.0",
    )

    @Test
    fun `shows the saved city count, the theme and the chosen units next to the device's`() = runTest {
        savedCityRepository.savedCities.value = listOf(SavedCitiesPreviewData.vienna, SavedCitiesPreviewData.split)
        val viewModel = viewModel()
        assertEquals(
            SettingsUiState.Success(
                savedCityCount = 2,
                themeMode = ThemeMode.System,
                units = UnitSettings(chosen = ChosenUnits(), device = UnitPreferences.Metric),
                notifications = NotificationSettings(),
                appVersion = "1.0",
            ),
            viewModel.uiState.first { it != SettingsUiState.Loading },
        )
    }

    @Test
    fun `each choice changes only its own unit`() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SettingsAction.ChooseTemperatureUnit(TemperatureUnit.Fahrenheit))
        viewModel.onAction(SettingsAction.ChooseSpeedUnit(SpeedUnit.MetersPerSecond))
        viewModel.onAction(SettingsAction.ChooseDistanceUnit(DistanceUnit.Miles))
        viewModel.onAction(SettingsAction.ChoosePressureUnit(PressureUnit.InchesOfMercury))

        assertEquals(
            ChosenUnits(
                temperature = TemperatureUnit.Fahrenheit,
                speed = SpeedUnit.MetersPerSecond,
                distance = DistanceUnit.Miles,
                pressure = PressureUnit.InchesOfMercury,
            ),
            repository.chosen.value,
        )
    }

    @Test
    fun `choosing a theme stores it and shows it`() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.ChooseThemeMode(ThemeMode.Dark))

        assertEquals(ThemeMode.Dark, themeRepository.themeMode.value)
        assertEquals(
            ThemeMode.Dark,
            (viewModel.uiState.first { it != SettingsUiState.Loading } as SettingsUiState.Success).themeMode,
        )
    }

    @Test
    fun `choosing no unit goes back to the device's`() = runTest {
        repository.chosen.value = ChosenUnits(speed = SpeedUnit.Knots, pressure = PressureUnit.Hectopascals)
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.ChooseSpeedUnit(null))

        assertEquals(ChosenUnits(pressure = PressureUnit.Hectopascals), repository.chosen.value)
    }

    @Test
    fun `the morning summary can be turned on, moved and turned off without losing its time`() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.SetNotification(NotificationType.MorningSummary, enabled = true))
        viewModel.onAction(SettingsAction.SetMorningSummaryTime(LocalTime.of(6, 30)))
        assertEquals(
            NotificationSettings(morningSummary = true, morningSummaryTime = LocalTime.of(6, 30)),
            (viewModel.uiState.first { it != SettingsUiState.Loading } as SettingsUiState.Success).notifications,
        )

        viewModel.onAction(SettingsAction.SetNotification(NotificationType.MorningSummary, enabled = false))
        assertEquals(
            NotificationSettings(morningSummary = false, morningSummaryTime = LocalTime.of(6, 30)),
            notificationSettingsRepository.notificationSettings.value,
        )
    }

    @Test
    fun `rain soon and severe weather are turned on and off apart from the others`() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SettingsAction.SetNotification(NotificationType.RainSoon, enabled = true))
        assertEquals(NotificationSettings(rainSoon = true), notificationSettingsRepository.notificationSettings.value)

        viewModel.onAction(SettingsAction.SetNotification(NotificationType.SevereWeather, enabled = true))
        assertEquals(
            NotificationSettings(rainSoon = true, severeWeather = true),
            notificationSettingsRepository.notificationSettings.value,
        )
        viewModel.onAction(SettingsAction.SetNotification(NotificationType.SevereWeather, enabled = false))

        viewModel.onAction(SettingsAction.SetNotification(NotificationType.MorningSummary, enabled = true))
        viewModel.onAction(SettingsAction.SetNotification(NotificationType.RainSoon, enabled = false))
        assertEquals(
            NotificationSettings(morningSummary = true),
            notificationSettingsRepository.notificationSettings.value,
        )
    }
}

/** Keeps the chosen units in memory, like the stored settings. */
private class FakeUnitPreferencesRepository : UnitPreferencesRepository {
    val chosen = MutableStateFlow(ChosenUnits())
    private val device = MutableStateFlow(UnitPreferences.Metric)

    override val unitSettings = combine(chosen, device) { chosen, device -> UnitSettings(chosen, device) }
    override val unitPreferences = unitSettings.map { it.effective }

    override suspend fun updateChosenUnits(transform: (ChosenUnits) -> ChosenUnits) = chosen.update(transform)
}

private class FakeThemeRepository : ThemeRepository {
    override val themeMode = MutableStateFlow(ThemeMode.System)

    override suspend fun setThemeMode(mode: ThemeMode) {
        themeMode.value = mode
    }
}

private class FakeNotificationSettingsRepository : NotificationSettingsRepository {
    override val notificationSettings = MutableStateFlow(NotificationSettings())

    override suspend fun updateNotificationSettings(transform: (NotificationSettings) -> NotificationSettings) =
        notificationSettings.update(transform)
}
