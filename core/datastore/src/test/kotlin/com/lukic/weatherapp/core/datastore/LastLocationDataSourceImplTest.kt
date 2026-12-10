package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import com.lukic.weatherapp.core.model.location.Coordinates
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class LastLocationDataSourceImplTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun TestScope.dataSource(file: File = folder.newFile("last_location.json").also { it.delete() }) =
        LastLocationDataSourceImpl(
            DataStoreFactory.create(
                serializer = LastLocationSerializer,
                corruptionHandler = ReplaceFileCorruptionHandler { LastLocationSerializer.defaultValue },
                scope = backgroundScope,
                produceFile = { file },
            ),
        )

    @Test
    fun `there is no position until one is stored, and the latest one wins`() = runTest {
        val dataSource = dataSource()
        assertNull(dataSource.lastLocation.first())

        dataSource.setLastLocation(Coordinates(45.81, 15.98))
        dataSource.setLastLocation(Coordinates(43.51, 16.44))

        assertEquals(Coordinates(43.51, 16.44), dataSource.lastLocation.first())
    }

    @Test
    fun `a corrupt or half-written file reads as no position`() = runTest {
        val corrupt = folder.newFile("corrupt.json").apply { writeText("{ not json") }
        val half = folder.newFile("half.json").apply { writeText("""{"latitude":45.81}""") }

        assertNull(dataSource(corrupt).lastLocation.first())
        assertNull(dataSource(half).lastLocation.first())
    }

    @Test
    fun `failing storage reads as no position and ignores changes`() = runTest {
        val dataSource = LastLocationDataSourceImpl(FailingDataStore())

        dataSource.setLastLocation(Coordinates(45.81, 15.98))

        assertNull(dataSource.lastLocation.first())
    }
}
