package com.lukic.weatherapp.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.lukic.weatherapp.core.database.dao.ForecastDao
import com.lukic.weatherapp.core.database.entity.ForecastEntryEntity
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ForecastDaoTest {

    private lateinit var database: WeatherDatabase
    private lateinit var dao: ForecastDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        dao = database.forecastDao()
    }

    @After
    fun closeDatabase() = database.close()

    @Test
    fun observeEmitsEntriesOrderedByTime() = runTest {
        dao.replace(KEY, listOf(entry(time = 300), entry(time = 100), entry(time = 200)))

        dao.observe(KEY).test {
            assertEquals(listOf(100L, 200L, 300L), awaitItem().map { it.timeEpochSeconds })
        }
    }

    @Test
    fun replaceDropsTheLocationsPreviousEntries() = runTest {
        dao.replace(KEY, listOf(entry(time = 100), entry(time = 200)))

        dao.replace(KEY, listOf(entry(time = 400)))

        dao.observe(KEY).test {
            assertEquals(listOf(400L), awaitItem().map { it.timeEpochSeconds })
        }
    }

    @Test
    fun replaceKeepsOtherLocations() = runTest {
        dao.replace("other", listOf(entry(locationKey = "other", time = 100)))

        dao.replace(KEY, listOf(entry(time = 200)))

        dao.observe("other").test {
            assertEquals(listOf(100L), awaitItem().map { it.timeEpochSeconds })
        }
    }

    @Test
    fun fetchedAtIsNullForUnknownLocationsAndStoredOtherwise() = runTest {
        assertNull(dao.getFetchedAt(KEY))

        dao.replace(KEY, listOf(entry(time = 100, fetchedAt = 1_234L), entry(time = 200, fetchedAt = 1_234L)))

        assertEquals(1_234L, dao.getFetchedAt(KEY))
    }

    @Test
    fun deleteFetchedBeforeRemovesOnlyOlderLocations() = runTest {
        dao.replace("old", listOf(entry(locationKey = "old", time = 100, fetchedAt = 1L)))
        dao.replace("new", listOf(entry(locationKey = "new", time = 100, fetchedAt = 3L)))

        dao.deleteFetchedBefore(2L)

        assertNull(dao.getFetchedAt("old"))
        assertEquals(3L, dao.getFetchedAt("new"))
    }

    private fun entry(locationKey: String = KEY, time: Long, fetchedAt: Long = 0L) = ForecastEntryEntity(
        locationKey = locationKey,
        timeEpochSeconds = time,
        temperatureKelvin = 290.0,
        condition = WeatherCondition.Rain,
        isDay = true,
        precipitationChance = 40,
        isHeavyPrecipitation = false,
        windSpeedMetersPerSecond = 4.0,
        windGustMetersPerSecond = null,
        utcOffsetSeconds = 7200,
        fetchedAtEpochMillis = fetchedAt,
    )

    private companion object {
        const val KEY = "4351_1644"
    }
}
