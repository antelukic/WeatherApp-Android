package com.lukic.weatherapp.core.database

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Checks the schemas exported to `core/database/schemas`. Each new database version adds a test here that
 * creates the previous version, fills it, migrates it and checks the data survived.
 */
@RunWith(AndroidJUnit4::class)
class WeatherDatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(InstrumentationRegistry.getInstrumentation(), WeatherDatabase::class.java)

    @Test
    fun aDatabaseFromTheExportedSchema_opensWithTheCurrentEntities() {
        helper.createDatabase(TEST_DATABASE, 2).close()

        // Room compares the stored schema's identity hash with the entities' and throws if they differ.
        val context = ApplicationProvider.getApplicationContext<Context>()
        Room.databaseBuilder(context, WeatherDatabase::class.java, TEST_DATABASE).build().apply {
            openHelper.writableDatabase
            close()
        }
    }

    @Test
    fun migration1To2_keepsTheCachedWeatherWithoutALanguage() {
        helper.createDatabase(TEST_DATABASE, 1).apply {
            execSQL(
                """
                INSERT INTO current_weather (locationKey, locationName, countryCode, latitude, longitude, condition,
                    isDay, temperatureKelvin, feelsLikeKelvin, humidity, pressureHectopascals, visibilityMeters,
                    windSpeedMetersPerSecond, uvIndex, observedAtEpochSeconds, utcOffsetSeconds, fetchedAtEpochMillis)
                VALUES ('4581_1598', 'Zagreb', 'HR', 45.81, 15.98, 'Clear', 1, 280.0, 278.0, 80, 1013.0, 10000.0,
                    3.0, 0.2, 1781517600, 3600, 1781517600000)
                """.trimIndent(),
            )
            close()
        }

        // Validates the migrated schema against version 2's export.
        helper.runMigrationsAndValidate(TEST_DATABASE, 2, true).use { database ->
            database.query("SELECT locationName, language FROM current_weather").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Zagreb", cursor.getString(0))
                // An empty language never matches the app's, so the first refresh downloads the name again.
                assertEquals("", cursor.getString(1))
            }
        }
    }

    private companion object {
        const val TEST_DATABASE = "migration-test.db"
    }
}
