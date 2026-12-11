package com.lukic.weatherapp.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.lukic.weatherapp.core.database.dao.CurrentWeatherDao
import com.lukic.weatherapp.core.database.entity.CurrentWeatherEntity
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CurrentWeatherDaoTest {

    private lateinit var database: WeatherDatabase
    private lateinit var dao: CurrentWeatherDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        dao = database.currentWeatherDao()
    }

    @After
    fun closeDatabase() = database.close()

    @Test
    fun observeEmitsNullUntilStoredThenTheEntity() = runTest {
        dao.observe("4351_1644").test {
            assertNull(awaitItem())

            dao.upsert(entity(locationKey = "4351_1644"))

            assertEquals(entity(locationKey = "4351_1644"), awaitItem())
        }
    }

    @Test
    fun upsertReplacesTheRowForTheSameLocation() = runTest {
        dao.upsert(entity(temperatureKelvin = 290.0, fetchedAt = 1L))
        dao.upsert(entity(temperatureKelvin = 295.0, fetchedAt = 2L))

        dao.observe(KEY).test {
            val stored = awaitItem()!!
            assertEquals(295.0, stored.temperatureKelvin, 0.0)
            assertEquals(2L, stored.fetchedAtEpochMillis)
        }
    }

    @Test
    fun languageIsNullForUnknownLocationsAndStoredOtherwise() = runTest {
        assertNull(dao.getLanguage(KEY))

        dao.upsert(entity())

        assertEquals("hr", dao.getLanguage(KEY))
    }

    @Test
    fun fetchedAtIsNullForUnknownLocationsAndStoredOtherwise() = runTest {
        assertNull(dao.getFetchedAt(KEY))

        dao.upsert(entity(fetchedAt = 1_234L))

        assertEquals(1_234L, dao.getFetchedAt(KEY))
    }

    @Test
    fun locationsAreStoredIndependently() = runTest {
        dao.upsert(entity(locationKey = "a", fetchedAt = 1L))
        dao.upsert(entity(locationKey = "b", fetchedAt = 2L))

        assertEquals(1L, dao.getFetchedAt("a"))
        assertEquals(2L, dao.getFetchedAt("b"))
    }

    @Test
    fun deleteFetchedBeforeRemovesOnlyOlderLocations() = runTest {
        dao.upsert(entity(locationKey = "old", fetchedAt = 1L))
        dao.upsert(entity(locationKey = "cutoff", fetchedAt = 2L))
        dao.upsert(entity(locationKey = "new", fetchedAt = 3L))

        dao.deleteFetchedBefore(2L)

        assertNull(dao.getFetchedAt("old"))
        assertEquals(2L, dao.getFetchedAt("cutoff"))
        assertEquals(3L, dao.getFetchedAt("new"))
    }

    private fun entity(locationKey: String = KEY, temperatureKelvin: Double = 294.15, fetchedAt: Long = 0L) =
        CurrentWeatherEntity(
            locationKey = locationKey,
            locationName = "Split",
            countryCode = "HR",
            latitude = 43.51,
            longitude = 16.44,
            condition = WeatherCondition.Clear,
            isDay = true,
            temperatureKelvin = temperatureKelvin,
            feelsLikeKelvin = 293.15,
            humidity = 64,
            pressureHectopascals = 1013.0,
            visibilityMeters = null,
            windSpeedMetersPerSecond = 4.0,
            uvIndex = null,
            observedAtEpochSeconds = 1_781_517_600,
            utcOffsetSeconds = 7200,
            fetchedAtEpochMillis = fetchedAt,
            language = "hr",
        )

    private companion object {
        const val KEY = "4351_1644"
    }
}
