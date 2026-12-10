package com.lukic.weatherapp.core.notifications

import android.app.Notification
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lukic.weatherapp.core.model.notification.SevereWeatherType
import com.lukic.weatherapp.core.model.units.Speed
import com.lukic.weatherapp.core.model.units.SpeedUnit
import java.time.Duration
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherNotifierTest {

    private val notifier = WeatherNotifier(ApplicationProvider.getApplicationContext())
    private val now = Instant.parse("2026-12-10T11:00:00Z")

    private fun event(type: SevereWeatherType, startHours: Long, endHours: Long) = SevereWeatherEvent(
        type = type,
        startsAt = now + Duration.ofHours(startHours),
        endsAt = now + Duration.ofHours(endHours),
        chance = 70,
        gust = Speed(25.0),
    )

    @Test
    fun severeWeather_goesToItsChannel_andRemovesItselfWhenTheLastEventIsOver() {
        val alert = SevereWeatherAlert(
            place = "Zagreb",
            events = listOf(
                event(SevereWeatherType.StrongWind, startHours = 1, endHours = 4),
                event(SevereWeatherType.Thunderstorm, startHours = 4, endHours = 10),
            ),
        )

        val notification = notifier.severeWeatherNotification(alert, SpeedUnit.KilometersPerHour, now)

        assertEquals(NotificationChannels.SEVERE_WEATHER, notification.channelId)
        assertEquals("Severe weather in Zagreb", notification.extras.getString(Notification.EXTRA_TITLE))
        assertEquals(Duration.ofHours(10).toMillis(), notification.timeoutAfter)
    }

    @Test
    fun severeWeather_showsGustsInTheChosenUnit() {
        val alert = SevereWeatherAlert("Zagreb", listOf(event(SevereWeatherType.StrongWind, 1, 4)))

        val notification = notifier.severeWeatherNotification(alert, SpeedUnit.KilometersPerHour, now)

        assertEquals("Strong wind in Zagreb", notification.extras.getString(Notification.EXTRA_TITLE))
        // 25 m/s is 90 km/h.
        val text = notification.extras.getCharSequence(Notification.EXTRA_TEXT).toString()
        assertTrue(text, text.endsWith("gusts up to 90 km/h"))
    }
}
