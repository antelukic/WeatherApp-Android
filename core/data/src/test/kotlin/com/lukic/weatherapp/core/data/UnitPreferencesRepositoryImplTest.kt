package com.lukic.weatherapp.core.data

import com.lukic.weatherapp.core.data.repository.UnitPreferencesRepositoryImpl
import com.lukic.weatherapp.core.data.units.DeviceUnitPreferencesSource
import com.lukic.weatherapp.core.datastore.UserPreferencesDataSource
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.core.model.units.ChosenUnits
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.units.UnitSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class UnitPreferencesRepositoryImplTest {

    private val device = FakeDeviceUnitPreferencesSource()
    private val userPreferences = FakeUserPreferencesDataSource()
    private val repository = UnitPreferencesRepositoryImpl(device, userPreferences)

    @Test
    fun `without chosen units the device's are used`() = runTest {
        device.unitPreferences.value = UnitPreferences.Metric.copy(temperature = TemperatureUnit.Fahrenheit)

        assertEquals(device.unitPreferences.value, repository.unitPreferences.first())
    }

    @Test
    fun `chosen units replace the device's, the rest follow the device`() = runTest {
        repository.updateChosenUnits { it.copy(speed = SpeedUnit.Knots) }

        assertEquals(UnitPreferences.Metric.copy(speed = SpeedUnit.Knots), repository.unitPreferences.first())

        device.unitPreferences.value = UnitPreferences.Metric.copy(pressure = PressureUnit.InchesOfMercury)

        assertEquals(
            UnitPreferences.Metric.copy(speed = SpeedUnit.Knots, pressure = PressureUnit.InchesOfMercury),
            repository.unitPreferences.first(),
        )
    }

    @Test
    fun `settings show the chosen units next to the device's`() = runTest {
        repository.updateChosenUnits { it.copy(temperature = TemperatureUnit.Celsius) }

        assertEquals(
            UnitSettings(chosen = ChosenUnits(temperature = TemperatureUnit.Celsius), device = UnitPreferences.Metric),
            repository.unitSettings.first(),
        )
    }
}

private class FakeDeviceUnitPreferencesSource : DeviceUnitPreferencesSource {
    override val unitPreferences = MutableStateFlow(UnitPreferences.Metric)
}

/** Keeps the chosen units in memory; the storage itself is tested in :core:datastore. */
private class FakeUserPreferencesDataSource : UserPreferencesDataSource {
    private val units = MutableStateFlow(ChosenUnits())
    override val chosenUnits: Flow<ChosenUnits> = units

    override suspend fun updateChosenUnits(transform: (ChosenUnits) -> ChosenUnits) = units.update(transform)

    override val themeMode: Flow<ThemeMode> = MutableStateFlow(ThemeMode.System)

    override suspend fun setThemeMode(mode: ThemeMode) = Unit

    override val notificationSettings: Flow<NotificationSettings> = MutableStateFlow(NotificationSettings())

    override suspend fun updateNotificationSettings(transform: (NotificationSettings) -> NotificationSettings) = Unit
}
