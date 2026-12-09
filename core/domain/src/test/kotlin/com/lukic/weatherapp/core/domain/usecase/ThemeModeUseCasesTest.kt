package com.lukic.weatherapp.core.domain.usecase

import com.lukic.weatherapp.core.domain.repository.ThemeRepository
import com.lukic.weatherapp.core.model.settings.ThemeMode
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.confirmVerified
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertSame
import org.junit.Test

class ThemeModeUseCasesTest {

    private val repository = mockk<ThemeRepository>()

    @Test
    fun `observe theme mode returns the repository flow from a single read`() {
        val themeMode = flowOf(ThemeMode.Dark)
        every { repository.themeMode } returns themeMode

        assertSame(themeMode, ObserveThemeModeUseCase(repository)())

        verify(exactly = 1) { repository.themeMode }
        confirmVerified(repository)
    }

    @Test
    fun `set theme mode passes the mode to the repository once`() = runTest {
        coEvery { repository.setThemeMode(ThemeMode.Light) } just runs

        SetThemeModeUseCase(repository)(ThemeMode.Light)

        coVerify(exactly = 1) { repository.setThemeMode(ThemeMode.Light) }
        confirmVerified(repository)
    }
}
