package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.UnitPreferencesRepository
import com.lukic.weatherapp.core.model.units.ChosenUnits
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.units.UnitSettings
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

class UnitSettingsUseCasesTest {

    private val repository = mockk<UnitPreferencesRepository>()

    @Test
    fun `observe unit settings returns the repository flow from a single read`() {
        val settings: Flow<UnitSettings> =
            flowOf(UnitSettings(chosen = ChosenUnits(), device = UnitPreferences.Metric))
        every { repository.unitSettings } returns settings

        assertSame(settings, ObserveUnitSettingsUseCase(repository)())

        verify(exactly = 1) { repository.unitSettings }
        confirmVerified(repository)
    }

    @Test
    fun `update chosen units passes the transform to the repository once`() = runTest {
        val transform: (ChosenUnits) -> ChosenUnits = { it.copy(temperature = null) }
        coEvery { repository.updateChosenUnits(transform) } just runs

        UpdateChosenUnitsUseCase(repository)(transform)

        coVerify(exactly = 1) { repository.updateChosenUnits(transform) }
        confirmVerified(repository)
    }
}
