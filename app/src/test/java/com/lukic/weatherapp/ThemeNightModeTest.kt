package com.lukic.weatherapp

import android.app.UiModeManager
import com.lukic.weatherapp.core.model.settings.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeNightModeTest {

    @Test
    fun `each theme maps to the night mode that shows it`() {
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ThemeMode.System.toNightMode())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ThemeMode.Light.toNightMode())
        assertEquals(UiModeManager.MODE_NIGHT_YES, ThemeMode.Dark.toNightMode())
    }
}
