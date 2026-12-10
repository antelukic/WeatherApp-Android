package com.lukic.weatherapp.core.database

import android.content.Context
import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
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
        helper.createDatabase(TEST_DATABASE, 1).close()

        // Room compares the stored schema's identity hash with the entities' and throws if they differ.
        val context = ApplicationProvider.getApplicationContext<Context>()
        Room.databaseBuilder(context, WeatherDatabase::class.java, TEST_DATABASE).build().apply {
            openHelper.writableDatabase
            close()
        }
    }

    private companion object {
        const val TEST_DATABASE = "migration-test.db"
    }
}
