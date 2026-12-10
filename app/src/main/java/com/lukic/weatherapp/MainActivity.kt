package com.lukic.weatherapp

import android.app.UiModeManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.getSystemService
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.navigation.WeatherNavDisplay
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: MainActivityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)
        // Stays until the chosen theme is read (a quick local read), so the app doesn't open in the phone's theme
        // and then switch.
        splashScreen.setKeepOnScreenCondition { viewModel.themeMode.value == null }
        handThemeToSystem()
        setContent {
            val themeMode by viewModel.themeMode.collectAsState()
            // The splash screen covers the app until the stored theme is read; follow the phone until then.
            val darkTheme = (themeMode ?: ThemeMode.System).isDark(systemIsDark = isSystemInDarkTheme())
            SideEffect(darkTheme) {
                // Edge to edge, with status and navigation bar icons following the app's theme, also when it
                // differs from the phone's. Runs before the first frame is drawn.
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) { darkTheme },
                    navigationBarStyle = SystemBarStyle.auto(LIGHT_SCRIM, DARK_SCRIM) { darkTheme },
                )
            }
            WeatherTheme(darkTheme = darkTheme) {
                WeatherNavDisplay()
            }
        }
    }

    /**
     * On Android 12+, hands the chosen theme to the system, so the launch screen and window open in it next
     * time. Also applied on start, e.g. after the settings were restored from a backup.
     */
    private fun handThemeToSystem() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        val uiModeManager = getSystemService<UiModeManager>() ?: return
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.themeMode.filterNotNull().collect { mode ->
                    uiModeManager.setApplicationNightMode(mode.toNightMode())
                }
            }
        }
    }

    private companion object {
        // The navigation bar scrims enableEdgeToEdge() uses by default (for 3-button navigation).
        val LIGHT_SCRIM = Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_SCRIM = Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}

/** The [UiModeManager] night mode that makes Android show the app in this theme. */
internal fun ThemeMode.toNightMode(): Int = when (this) {
    ThemeMode.System -> UiModeManager.MODE_NIGHT_AUTO
    ThemeMode.Light -> UiModeManager.MODE_NIGHT_NO
    ThemeMode.Dark -> UiModeManager.MODE_NIGHT_YES
}
