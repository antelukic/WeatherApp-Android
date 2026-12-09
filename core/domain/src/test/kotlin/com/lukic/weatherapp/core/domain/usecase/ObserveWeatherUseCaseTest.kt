package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.WeatherRepository
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.model.weather.LocationWeather
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import java.time.ZoneOffset
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveWeatherUseCaseTest {

    private val coordinates = Coordinates(latitude = 43.51, longitude = 16.44)
    private val repository = mockk<WeatherRepository>()
    private val current = mockk<CurrentWeather>()
    private val forecast = Forecast(hourly = emptyList(), daily = emptyList(), utcOffset = ZoneOffset.UTC)

    @Test
    fun `combines current weather and forecast of the requested location`() = runTest {
        stub(current = current, forecast = forecast)

        assertEquals(LocationWeather(current, forecast), ObserveWeatherUseCase(repository)(coordinates).first())

        verify(exactly = 1) { repository.observeCurrentWeather(coordinates) }
        verify(exactly = 1) { repository.observeForecast(coordinates) }
        confirmVerified(repository)
    }

    @Test
    fun `current weather without a forecast is still weather`() = runTest {
        stub(current = current, forecast = null)

        assertEquals(LocationWeather(current, forecast = null), ObserveWeatherUseCase(repository)(coordinates).first())
    }

    @Test
    fun `no current weather means no weather, even with a forecast`() = runTest {
        stub(current = null, forecast = forecast)

        assertEquals(null, ObserveWeatherUseCase(repository)(coordinates).first())
    }

    private fun stub(current: CurrentWeather?, forecast: Forecast?) {
        every { repository.observeCurrentWeather(coordinates) } returns flowOf(current)
        every { repository.observeForecast(coordinates) } returns flowOf(forecast)
    }
}
