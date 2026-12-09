package com.lukic.weatherapp.core.model.settings

/** Whether the app looks light or dark; [System] follows the phone's dark theme setting. */
enum class ThemeMode {
    System,
    Light,
    Dark,
    ;

    /** Whether to show the dark theme while the phone's own dark theme is [systemIsDark]. */
    fun isDark(systemIsDark: Boolean): Boolean = when (this) {
        System -> systemIsDark
        Light -> false
        Dark -> true
    }
}
