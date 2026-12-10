package com.lukic.weatherapp.feature.widget

import android.content.Context
import android.content.Intent
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.testing.unit.runGlanceAppWidgetUnitTest
import androidx.glance.testing.unit.hasContentDescription
import androidx.glance.testing.unit.hasText
import androidx.glance.testing.unit.hasTextEqualTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.TemperatureRange
import com.lukic.weatherapp.core.model.weather.WeatherCondition
import com.lukic.weatherapp.feature.widget.WidgetTestData.celsius
import com.lukic.weatherapp.feature.widget.WidgetTestData.currentWeather
import com.lukic.weatherapp.feature.widget.WidgetTestData.hour
import java.time.Duration
import java.time.Instant
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherWidgetContentTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val now = Instant.parse("2026-12-09T13:00:00Z")
    private val openApp = Intent(Intent.ACTION_MAIN)

    private fun ready(updatedAt: Instant? = null, units: UnitPreferences = UnitPreferences.Metric) =
        WidgetWeather.Ready(
            current = currentWeather(temperature = 6.4, condition = WeatherCondition.Clear),
            today = TemperatureRange(low = celsius(1.0), high = celsius(9.0)),
            hours = (1..WIDGET_HOURS).map { step ->
                hour(now.plus(Duration.ofHours(3L * step)), temperature = 10.0 + step)
            },
            units = units,
            updatedAt = updatedAt,
        )

    @Test
    fun small_showsPlaceAndTemperatureOnly() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(DpSize(150.dp, 150.dp))
        provideComposable { WeatherWidgetContent(ready(), openApp) }

        onNode(hasText("Zagreb")).assertExists()
        onNode(hasTextEqualTo("6°")).assertExists()
        onNode(hasText("Clear")).assertDoesNotExist()
        onNode(hasText("H 9° · L 1°")).assertDoesNotExist()
        // Read as one sentence by screen readers.
        onNode(hasContentDescription("Zagreb, 6°C, Clear, High 9°, low 1°")).assertExists()
    }

    @Test
    fun medium_addsConditionAndTodaysRange_butNotTheHours() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(DpSize(330.dp, 180.dp))
        provideComposable { WeatherWidgetContent(ready(), openApp) }

        onNode(hasText("Clear")).assertExists()
        onNode(hasText("H 9° · L 1°")).assertExists()
        onNode(hasTextEqualTo("11°")).assertDoesNotExist()
    }

    @Test
    fun large_addsTheComingHours() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(DpSize(330.dp, 300.dp))
        provideComposable { WeatherWidgetContent(ready(), openApp) }

        (1..WIDGET_HOURS).forEach { step -> onNode(hasTextEqualTo("${10 + step}°")).assertExists() }
    }

    @Test
    fun temperaturesFollowTheChosenUnit() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(DpSize(330.dp, 180.dp))
        val fahrenheit = UnitPreferences.Metric.copy(temperature = TemperatureUnit.Fahrenheit)
        provideComposable { WeatherWidgetContent(ready(units = fahrenheit), openApp) }

        onNode(hasTextEqualTo("44°")).assertExists()
        onNode(hasText("H 48° · L 34°")).assertExists()
    }

    @Test
    fun oldWeather_saysWhenItWasUpdated() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(DpSize(330.dp, 180.dp))
        provideComposable { WeatherWidgetContent(ready(updatedAt = now), openApp) }

        // "hasText" matches part of a text.
        onNode(hasText("Updated ")).assertExists()
    }

    @Test
    fun freshWeather_doesNotSayWhenItWasUpdated() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(DpSize(330.dp, 180.dp))
        provideComposable { WeatherWidgetContent(ready(), openApp) }

        onNode(hasText("Updated ")).assertDoesNotExist()
    }

    @Test
    fun withoutAPosition_asksToOpenTheApp() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(DpSize(150.dp, 150.dp))
        provideComposable { WeatherWidgetContent(WidgetWeather.NoLocation, openApp) }

        onNode(hasText("Open the app to see the weather here")).assertExists()
    }

    @Test
    fun withoutLocationAccess_asksForIt() = runGlanceAppWidgetUnitTest {
        setContext(context)
        setAppWidgetSize(DpSize(150.dp, 150.dp))
        provideComposable { WeatherWidgetContent(WidgetWeather.NoLocationAccess, openApp) }

        onNode(hasText("Allow location access to see the weather here")).assertExists()
    }
}
