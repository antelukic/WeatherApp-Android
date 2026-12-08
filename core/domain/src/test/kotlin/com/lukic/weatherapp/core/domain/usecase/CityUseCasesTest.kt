package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.CityRepository
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.result.DataResult
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Test

class CityUseCasesTest {

    private val repository = mockk<CityRepository>()
    private val city = City(name = "Vienna", state = null, countryCode = "AT", coordinates = Coordinates(48.21, 16.37))

    @Test
    fun `search forwards the query and returns the repository result from a single call`() = runTest {
        val result = DataResult.Success(listOf(city))
        coEvery { repository.searchCities("Vienna") } returns result

        assertSame(result, SearchCitiesUseCase(repository)("Vienna"))

        coVerify(exactly = 1) { repository.searchCities("Vienna") }
        confirmVerified(repository)
    }

    @Test
    fun `observe recent cities returns the repository flow from a single read`() {
        val recent: Flow<List<City>> = flowOf(listOf(city))
        every { repository.recentCities } returns recent

        assertSame(recent, ObserveRecentCitiesUseCase(repository)())

        verify(exactly = 1) { repository.recentCities }
        confirmVerified(repository)
    }

    @Test
    fun `add recent city forwards the city once`() = runTest {
        coEvery { repository.addRecentCity(city) } just runs

        AddRecentCityUseCase(repository)(city)

        coVerify(exactly = 1) { repository.addRecentCity(city) }
        confirmVerified(repository)
    }

    @Test
    fun `remove recent city forwards the city once`() = runTest {
        coEvery { repository.removeRecentCity(city) } just runs

        RemoveRecentCityUseCase(repository)(city)

        coVerify(exactly = 1) { repository.removeRecentCity(city) }
        confirmVerified(repository)
    }

    @Test
    fun `clear recent cities calls the repository once`() = runTest {
        coEvery { repository.clearRecentCities() } just runs

        ClearRecentCitiesUseCase(repository)()

        coVerify(exactly = 1) { repository.clearRecentCities() }
        confirmVerified(repository)
    }
}
