package com.lukic.weatherapp.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.cash.turbine.test
import com.lukic.weatherapp.core.database.dao.RecentCityDao
import com.lukic.weatherapp.core.database.entity.RecentCityEntity
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RecentCityDaoTest {

    private lateinit var database: WeatherDatabase
    private lateinit var dao: RecentCityDao

    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WeatherDatabase::class.java).build()
        dao = database.recentCityDao()
    }

    @After
    fun closeDatabase() = database.close()

    @Test
    fun observeEmitsNewestFirst() = runTest {
        dao.add(city(key = "a", pickedAt = 1), keep = KEEP)
        dao.add(city(key = "b", pickedAt = 3), keep = KEEP)
        dao.add(city(key = "c", pickedAt = 2), keep = KEEP)

        dao.observe().test {
            assertEquals(listOf("b", "c", "a"), awaitItem().map { it.locationKey })
        }
    }

    @Test
    fun addingAStoredCityMovesItToTheTopWithoutDuplicating() = runTest {
        dao.add(city(key = "a", pickedAt = 1), keep = KEEP)
        dao.add(city(key = "b", pickedAt = 2), keep = KEEP)

        dao.add(city(key = "a", pickedAt = 3), keep = KEEP)

        dao.observe().test {
            assertEquals(listOf("a", "b"), awaitItem().map { it.locationKey })
        }
    }

    @Test
    fun addKeepsOnlyTheNewestCities() = runTest {
        (1..7).forEach { dao.add(city(key = "city$it", pickedAt = it.toLong()), keep = KEEP) }

        dao.observe().test {
            assertEquals(listOf("city7", "city6", "city5", "city4", "city3"), awaitItem().map { it.locationKey })
        }
    }

    @Test
    fun deleteRemovesOneCityAndDeleteAllRemovesEverything() = runTest {
        dao.add(city(key = "a", pickedAt = 1), keep = KEEP)
        dao.add(city(key = "b", pickedAt = 2), keep = KEEP)

        dao.delete("a")
        dao.observe().test {
            assertEquals(listOf("b"), awaitItem().map { it.locationKey })
        }

        dao.deleteAll()
        dao.observe().test {
            assertEquals(emptyList<RecentCityEntity>(), awaitItem())
        }
    }

    private fun city(key: String, pickedAt: Long) = RecentCityEntity(
        locationKey = key,
        name = "Vienna",
        state = null,
        countryCode = "AT",
        latitude = 48.21,
        longitude = 16.37,
        pickedAtEpochMillis = pickedAt,
    )

    private companion object {
        const val KEEP = 5
    }
}
