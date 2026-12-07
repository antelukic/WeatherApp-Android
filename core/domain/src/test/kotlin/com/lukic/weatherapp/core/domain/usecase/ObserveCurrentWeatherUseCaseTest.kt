package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertSame
import org.junit.Test

class ObserveCurrentWeatherUseCaseTest {

    private val repository = mockk<WeatherRepository>()
    private val observeCurrentWeather = ObserveCurrentWeatherUseCase(repository)

    @Test
    fun `returns the repository flow for the requested coordinates from a single call`() {
        val coordinates = Coordinates(latitude = 43.51, longitude = 16.44)
        val weather: Flow<CurrentWeather?> = flowOf(null)
        every { repository.observeCurrentWeather(coordinates) } returns weather

        assertSame(weather, observeCurrentWeather(coordinates))

        verify(exactly = 1) { repository.observeCurrentWeather(coordinates) }
        confirmVerified(repository)
    }
}
