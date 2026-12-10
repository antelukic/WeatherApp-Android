package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.notification.AnnouncedRain
import com.lukic.weatherapp.core.model.notification.AnnouncedSevereWeather
import com.lukic.weatherapp.core.model.notification.SevereWeatherType
import java.io.File
import java.time.Instant
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class NotificationHistoryDataSourceImplTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun TestScope.dataSource(file: File = folder.newFile("notification_history.json").also { it.delete() }) =
        NotificationHistoryDataSourceImpl(
            DataStoreFactory.create(
                serializer = NotificationHistorySerializer,
                corruptionHandler = ReplaceFileCorruptionHandler { NotificationHistorySerializer.defaultValue },
                scope = backgroundScope,
                produceFile = { file },
            ),
        )

    private val zagreb = Coordinates(45.81, 15.98)

    @Test
    fun `nothing is remembered until stored, the latest wins, and it can be forgotten`() = runTest {
        val dataSource = dataSource()
        assertNull(dataSource.announcedRain.first())

        dataSource.setAnnouncedRain(AnnouncedRain(Instant.parse("2026-12-10T15:00:00Z"), zagreb))
        dataSource.setAnnouncedRain(AnnouncedRain(Instant.parse("2026-12-10T21:00:00Z"), zagreb))
        assertEquals(AnnouncedRain(Instant.parse("2026-12-10T21:00:00Z"), zagreb), dataSource.announcedRain.first())

        dataSource.setAnnouncedRain(null)
        assertNull(dataSource.announcedRain.first())
    }

    @Test
    fun `a corrupt or half-written file reads as nothing remembered`() = runTest {
        val corrupt = folder.newFile("corrupt.json").apply { writeText("{ not json") }
        val half = folder.newFile("half.json").apply { writeText("""{"rainAlertedUntil":1765378800000}""") }

        assertNull(dataSource(corrupt).announcedRain.first())
        assertNull(dataSource(half).announcedRain.first())
    }

    @Test
    fun `failing storage reads as nothing remembered and ignores changes`() = runTest {
        val dataSource = NotificationHistoryDataSourceImpl(FailingDataStore())

        dataSource.setAnnouncedRain(AnnouncedRain(Instant.parse("2026-12-10T15:00:00Z"), zagreb))

        assertNull(dataSource.announcedRain.first())
    }

    @Test
    fun `severe weather is remembered per type apart from rain, and can be forgotten`() = runTest {
        val dataSource = dataSource()
        val severe = AnnouncedSevereWeather(
            until = mapOf(
                SevereWeatherType.Thunderstorm to Instant.parse("2026-12-10T15:00:00Z"),
                SevereWeatherType.StrongWind to Instant.parse("2026-12-10T21:00:00Z"),
            ),
            coordinates = zagreb,
        )

        dataSource.setAnnouncedSevereWeather(severe)
        dataSource.setAnnouncedRain(AnnouncedRain(Instant.parse("2026-12-10T12:00:00Z"), zagreb))
        assertEquals(severe, dataSource.announcedSevereWeather.first())

        dataSource.setAnnouncedSevereWeather(null)
        assertNull(dataSource.announcedSevereWeather.first())
        assertEquals(AnnouncedRain(Instant.parse("2026-12-10T12:00:00Z"), zagreb), dataSource.announcedRain.first())
    }

    @Test
    fun `unknown severe weather types from a newer version are dropped`() = runTest {
        val file = folder.newFile("newer.json").apply {
            writeText(
                """{"severeUntil":{"thunderstorm":1765378800000,"hail":1765378800000},""" +
                    """"severeLatitude":45.81,"severeLongitude":15.98}""",
            )
        }

        assertEquals(
            AnnouncedSevereWeather(
                until = mapOf(SevereWeatherType.Thunderstorm to Instant.ofEpochMilli(1_765_378_800_000)),
                coordinates = zagreb,
            ),
            dataSource(file).announcedSevereWeather.first(),
        )
    }
}
