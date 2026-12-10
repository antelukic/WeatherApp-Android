package com.lukic.weatherapp.core.notifications

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import java.time.Clock
import java.time.LocalTime
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotificationSchedulersTest {

    private lateinit var workManager: WorkManager

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        workManager = WorkManager.getInstance(context)
    }

    private fun work(name: String): List<WorkInfo> =
        workManager.getWorkInfosForUniqueWork(name).get().filterNot { it.state.isFinished }

    @Test
    fun checks_runEvery3HoursWithAConnection_andStopWhenCancelled() {
        val scheduler = WeatherCheckScheduler(workManager)

        WeatherCheck.entries.forEach { check ->
            scheduler.ensureScheduled(check)
            val info = work(check.workName).single()
            assertEquals(TimeUnit.HOURS.toMillis(3), info.periodicityInfo?.repeatIntervalMillis)
            assertEquals(NetworkType.CONNECTED, info.constraints.requiredNetworkType)

            // Scheduling again keeps the same work, so its timing isn't reset.
            scheduler.ensureScheduled(check)
            assertEquals(info.id, work(check.workName).single().id)
        }

        scheduler.cancel(WeatherCheck.RainSoon)
        assertTrue(work(WeatherCheck.RainSoon.workName).isEmpty())
        assertEquals(1, work(WeatherCheck.SevereWeather.workName).size)
    }

    @Test
    fun morningSummary_keepsAPendingRun_butAUserChangeReplacesIt() {
        val scheduler = MorningSummaryScheduler(workManager, Clock.systemUTC())

        scheduler.ensureScheduled(LocalTime.of(7, 0))
        val first = work("morning_summary").single()
        assertEquals(NetworkType.CONNECTED, first.constraints.requiredNetworkType)

        scheduler.ensureScheduled(LocalTime.of(7, 0))
        assertEquals(first.id, work("morning_summary").single().id)

        scheduler.schedule(LocalTime.of(6, 30))
        assertNotEquals(first.id, work("morning_summary").single().id)

        scheduler.cancel()
        assertTrue(work("morning_summary").isEmpty())
    }
}
