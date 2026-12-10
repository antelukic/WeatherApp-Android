package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import com.lukic.weatherapp.core.model.settings.NotificationSettings
import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.core.model.units.ChosenUnits
import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import java.io.File
import java.time.LocalTime
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UserPreferencesDataSourceImplTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun TestScope.dataSource(file: File = folder.newFile("user_preferences.json").also { it.delete() }) =
        UserPreferencesDataSourceImpl(
            DataStoreFactory.create(
                serializer = UserPreferencesSerializer,
                corruptionHandler = ReplaceFileCorruptionHandler { UserPreferencesSerializer.defaultValue },
                scope = backgroundScope,
                produceFile = { file },
            ),
        )

    @Test
    fun `every unit follows the device until one is chosen`() = runTest {
        assertEquals(ChosenUnits(), dataSource().chosenUnits.first())
    }

    @Test
    fun `chosen units are stored and can go back to the device's`() = runTest {
        val dataSource = dataSource()
        val all = ChosenUnits(
            temperature = TemperatureUnit.Fahrenheit,
            speed = SpeedUnit.Knots,
            distance = DistanceUnit.Miles,
            pressure = PressureUnit.MillimetersOfMercury,
        )

        dataSource.updateChosenUnits { all }
        assertEquals(all, dataSource.chosenUnits.first())

        dataSource.updateChosenUnits { it.copy(speed = null) }
        assertEquals(all.copy(speed = null), dataSource.chosenUnits.first())
    }

    @Test
    fun `every unit reads back as stored`() = runTest {
        val dataSource = dataSource()
        val units = TemperatureUnit.entries.map { ChosenUnits(temperature = it) } +
            SpeedUnit.entries.map { ChosenUnits(speed = it) } +
            DistanceUnit.entries.map { ChosenUnits(distance = it) } +
            PressureUnit.entries.map { ChosenUnits(pressure = it) }

        units.forEach { chosen ->
            dataSource.updateChosenUnits { chosen }
            assertEquals(chosen, dataSource.chosenUnits.first())
        }
    }

    @Test
    fun `a unit this version doesn't know follows the device and is dropped on the next change`() = runTest {
        val file = folder.newFile("newer.json").apply { writeText("""{"speedUnit":"beaufort"}""") }
        val dataSource = dataSource(file)

        assertEquals(ChosenUnits(), dataSource.chosenUnits.first())

        dataSource.updateChosenUnits { it.copy(temperature = TemperatureUnit.Celsius) }

        assertEquals(ChosenUnits(temperature = TemperatureUnit.Celsius), dataSource.chosenUnits.first())
        assertFalse(file.readText(), file.readText().contains("beaufort"))
    }

    @Test
    fun `a corrupt file resets every unit to the device's`() = runTest {
        val file = folder.newFile("corrupt.json").apply { writeText("{ not json") }

        assertEquals(ChosenUnits(), dataSource(file).chosenUnits.first())
    }

    @Test
    fun `failing storage reads as the device's units and ignores changes`() = runTest {
        val dataSource = UserPreferencesDataSourceImpl(FailingDataStore())

        dataSource.updateChosenUnits { it.copy(speed = SpeedUnit.Knots) }

        assertEquals(ChosenUnits(), dataSource.chosenUnits.first())
    }

    @Test
    fun `the theme follows the phone until one is chosen, and every theme reads back as stored`() = runTest {
        val dataSource = dataSource()
        assertEquals(ThemeMode.System, dataSource.themeMode.first())

        ThemeMode.entries.forEach { mode ->
            dataSource.setThemeMode(mode)
            assertEquals(mode, dataSource.themeMode.first())
        }
    }

    @Test
    fun `the theme and the units are stored independently`() = runTest {
        val dataSource = dataSource()

        dataSource.setThemeMode(ThemeMode.Dark)
        dataSource.updateChosenUnits { it.copy(speed = SpeedUnit.Knots) }

        assertEquals(ThemeMode.Dark, dataSource.themeMode.first())
        assertEquals(ChosenUnits(speed = SpeedUnit.Knots), dataSource.chosenUnits.first())
    }

    @Test
    fun `a theme this version doesn't know follows the phone`() = runTest {
        val file = folder.newFile("newer_theme.json").apply { writeText("""{"themeMode":"amoled"}""") }

        assertEquals(ThemeMode.System, dataSource(file).themeMode.first())
    }

    @Test
    fun `notifications are off at 7 00 until changed, and changes read back as stored`() = runTest {
        val dataSource = dataSource()
        assertEquals(NotificationSettings(), dataSource.notificationSettings.first())

        val changed =
            NotificationSettings(
                morningSummary = true,
                morningSummaryTime = LocalTime.of(23, 59),
                rainSoon = true,
                severeWeather = true,
            )
        dataSource.updateNotificationSettings { changed }

        assertEquals(changed, dataSource.notificationSettings.first())
    }

    @Test
    fun `a stored time out of range reads as the default time`() = runTest {
        val file = folder.newFile("bad_time.json").apply {
            writeText("""{"morningSummary":true,"morningSummaryMinuteOfDay":1440}""")
        }

        assertEquals(NotificationSettings(morningSummary = true), dataSource(file).notificationSettings.first())
    }

    @Test
    fun `notification settings are stored apart from the theme`() = runTest {
        val dataSource = dataSource()

        dataSource.updateNotificationSettings { it.copy(morningSummary = true) }
        dataSource.setThemeMode(ThemeMode.Light)

        assertEquals(NotificationSettings(morningSummary = true), dataSource.notificationSettings.first())
        assertEquals(ThemeMode.Light, dataSource.themeMode.first())
    }
}
