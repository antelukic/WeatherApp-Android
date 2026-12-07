package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import com.lukic.weatherapp.core.model.result.NetworkError
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Test

class RefreshCurrentWeatherUseCaseTest {

    private val coordinates = Coordinates(latitude = 43.51, longitude = 16.44)
    private val repository = mockk<WeatherRepository>()
    private val refreshCurrentWeather = RefreshCurrentWeatherUseCase(repository)

    @Test
    fun `forwards coordinates and force flag and returns the repository result from a single call`() = runTest {
        val result = DataResult.Failure(NetworkError.NoInternet)
        coEvery { repository.refreshCurrentWeather(coordinates, force = true) } returns result

        assertSame(result, refreshCurrentWeather(coordinates, force = true))

        coVerify(exactly = 1) { repository.refreshCurrentWeather(coordinates, force = true) }
        confirmVerified(repository)
    }

    @Test
    fun `refresh is not forced by default`() = runTest {
        coEvery { repository.refreshCurrentWeather(coordinates, force = false) } returns DataResult.Success(Unit)

        refreshCurrentWeather(coordinates)

        coVerify(exactly = 1) { repository.refreshCurrentWeather(coordinates, force = false) }
        confirmVerified(repository)
    }
}
