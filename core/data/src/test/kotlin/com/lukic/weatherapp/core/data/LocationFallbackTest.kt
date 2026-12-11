package com.lukic.weatherapp.core.data

import com.lukic.weatherapp.core.data.location.locateFallingBackToApproximate
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.LocationError
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class LocationFallbackTest {

    private val zagreb = Coordinates(latitude = 45.81, longitude = 15.98)
    private val requested = mutableListOf<String>()

    private suspend fun locate(
        hasLocationPermission: Boolean = true,
        answer: (String) -> Coordinates?,
    ): DataResult<Coordinates, LocationError> = locateFallingBackToApproximate(
        precise = PRECISE,
        approximate = APPROXIMATE,
        hasLocationPermission = { hasLocationPermission },
        locate = { request ->
            requested += request
            answer(request)
        },
    )

    @Test
    fun `the precise request's answer is used`() = runTest {
        assertEquals(DataResult.Success(zagreb), locate { zagreb })
        assertEquals(listOf(PRECISE), requested)
    }

    @Test
    fun `when an old Play services refuses the precise request, the approximate one is used`() = runTest {
        val result = locate { request -> if (request == PRECISE) throw SecurityException() else zagreb }

        assertEquals(DataResult.Success(zagreb), result)
        assertEquals(listOf(PRECISE, APPROXIMATE), requested)
    }

    @Test
    fun `when location access was revoked, it reports the missing permission without asking again`() = runTest {
        val result = locate(hasLocationPermission = false) { throw SecurityException() }

        assertEquals(DataResult.Failure(LocationError.PermissionDenied), result)
        assertEquals(listOf(PRECISE), requested)
    }

    @Test
    fun `when the approximate request is refused too, it reports the missing permission`() = runTest {
        assertEquals(DataResult.Failure(LocationError.PermissionDenied), locate { throw SecurityException() })
    }

    @Test
    fun `when no position is found, the location is unavailable`() = runTest {
        assertEquals(DataResult.Failure(LocationError.Unavailable), locate { null })
    }

    @Test
    fun `when the approximate request finds no position, the location is unavailable`() = runTest {
        val result = locate { request -> if (request == PRECISE) throw SecurityException() else null }

        assertEquals(DataResult.Failure(LocationError.Unavailable), result)
    }

    private companion object {
        const val PRECISE = "precise"
        const val APPROXIMATE = "approximate"
    }
}
