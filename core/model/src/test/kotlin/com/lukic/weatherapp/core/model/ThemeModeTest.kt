package com.lukic.weatherapp.core.model

import com.lukic.weatherapp.core.model.settings.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeModeTest {

    @Test
    fun `system follows the phone, light and dark ignore it`() {
        assertEquals(listOf(false, true), listOf(false, true).map { ThemeMode.System.isDark(systemIsDark = it) })
        assertEquals(listOf(false, false), listOf(false, true).map { ThemeMode.Light.isDark(systemIsDark = it) })
        assertEquals(listOf(true, true), listOf(false, true).map { ThemeMode.Dark.isDark(systemIsDark = it) })
    }
}
