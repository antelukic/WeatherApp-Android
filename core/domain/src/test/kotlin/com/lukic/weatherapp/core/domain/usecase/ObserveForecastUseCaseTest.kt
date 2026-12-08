package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.weather.Forecast
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertSame
import org.junit.Test

class ObserveForecastUseCaseTest {

    private val repository = mockk<WeatherRepository>()
    private val observeForecast = ObserveForecastUseCase(repository)

    @Test
    fun `returns the repository forecast flow for the requested coordinates from a single call`() {
        val coordinates = Coordinates(latitude = 43.51, longitude = 16.44)
        val forecast: Flow<Forecast?> = flowOf(null)
        every { repository.observeForecast(coordinates) } returns forecast

        assertSame(forecast, observeForecast(coordinates))

        verify(exactly = 1) { repository.observeForecast(coordinates) }
        confirmVerified(repository)
    }
}
