package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.model.units.UnitPreferences
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertSame
import org.junit.Test

class ObserveUnitPreferencesUseCaseTest {

    private val repository = mockk<UnitPreferencesRepository>()
    private val observeUnitPreferences = ObserveUnitPreferencesUseCase(repository)

    @Test
    fun `returns the repository flow from a single read`() {
        val preferences: Flow<UnitPreferences> = flowOf(UnitPreferences.Metric)
        every { repository.unitPreferences } returns preferences

        assertSame(preferences, observeUnitPreferences())

        verify(exactly = 1) { repository.unitPreferences }
        confirmVerified(repository)
    }
}
