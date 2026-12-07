package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.LocationRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Test

class GetCurrentLocationUseCaseTest {

    private val repository = mockk<LocationRepository>()
    private val getCurrentLocation = GetCurrentLocationUseCase(repository)

    @Test
    fun `returns the repository result from a single call`() = runTest {
        val result = DataResult.Success(Coordinates(latitude = 43.51, longitude = 16.44))
        coEvery { repository.getCurrentLocation() } returns result

        assertSame(result, getCurrentLocation())

        coVerify(exactly = 1) { repository.getCurrentLocation() }
        confirmVerified(repository)
    }
}
