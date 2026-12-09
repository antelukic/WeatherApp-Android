package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.SavedCityRepository
import com.lukic.weatherapp.core.domain.repository.SavedCityRepository.Companion.MAX_SAVED_CITIES
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.location.Coordinates
import com.lukic.weatherapp.core.model.location.SavedCityStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class SavedCityUseCasesTest {

    private val repository = mockk<SavedCityRepository>()
    private val vienna = city("Vienna", 48.21)
    private val otherCities = List(MAX_SAVED_CITIES) { index -> city("City $index", index.toDouble()) }

    @Test
    fun `observe saved cities returns the repository flow from a single read`() {
        val saved: Flow<List<City>> = flowOf(listOf(vienna))
        every { repository.savedCities } returns saved

        assertSame(saved, ObserveSavedCitiesUseCase(repository)())

        verify(exactly = 1) { repository.savedCities }
        confirmVerified(repository)
    }

    @Test
    fun `status tells whether the city is saved and whether the limit blocks saving it`() = runTest {
        val status = ObserveSavedCityStatusUseCase(repository)

        every { repository.savedCities } returns flowOf(listOf(city("Vienna", 48.2101)))
        assertEquals(SavedCityStatus(isSaved = true), status(vienna).first())

        every { repository.savedCities } returns flowOf(otherCities.drop(1))
        assertEquals(SavedCityStatus(isSaved = false, isLimitReached = false), status(vienna).first())

        every { repository.savedCities } returns flowOf(otherCities)
        assertEquals(SavedCityStatus(isSaved = false, isLimitReached = true), status(vienna).first())
    }

    @Test
    fun `toggle delegates to the repository`() = runTest {
        coEvery { repository.toggleCity(vienna) } returns Unit

        ToggleSavedCityUseCase(repository)(vienna)

        coVerify(exactly = 1) { repository.toggleCity(vienna) }
        confirmVerified(repository)
    }

    @Test
    fun `remove, restore and move delegate to the repository`() = runTest {
        coEvery { repository.removeCity(vienna) } returns Unit
        coEvery { repository.restoreCity(vienna, 1) } returns Unit
        coEvery { repository.moveCity(vienna, 2) } returns Unit

        RemoveSavedCityUseCase(repository)(vienna)
        RestoreSavedCityUseCase(repository)(vienna, index = 1)
        MoveSavedCityUseCase(repository)(vienna, toIndex = 2)

        coVerify(exactly = 1) {
            repository.removeCity(vienna)
            repository.restoreCity(vienna, 1)
            repository.moveCity(vienna, 2)
        }
        confirmVerified(repository)
    }

    private fun city(name: String, latitude: Double) =
        City(name = name, state = null, countryCode = "AT", coordinates = Coordinates(latitude, 16.37))
}
