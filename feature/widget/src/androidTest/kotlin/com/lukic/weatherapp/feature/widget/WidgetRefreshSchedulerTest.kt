package com.lukic.weatherapp.feature.widget

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.work.NetworkType
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WidgetRefreshSchedulerTest {

    private lateinit var workManager: WorkManager
    private lateinit var scheduler: WidgetRefreshScheduler

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(context)
        workManager = WorkManager.getInstance(context)
        scheduler = WidgetRefreshScheduler(workManager)
    }

    private fun work(): List<WorkInfo> = workManager.getWorkInfosForUniqueWork(WidgetRefreshScheduler.WORK_NAME)
        .get()
        .filterNot { it.state.isFinished }

    @Test
    fun refreshes_runEvery30Minutes_withOrWithoutAConnection() {
        scheduler.ensureScheduled()

        val refresh = work().single()
        assertEquals(TimeUnit.MINUTES.toMillis(30), refresh.periodicityInfo?.repeatIntervalMillis)
        // Also offline, so an old update is redrawn with its time.
        assertEquals(NetworkType.NOT_REQUIRED, refresh.constraints.requiredNetworkType)
    }

    @Test
    fun schedulingAgain_keepsOneRefresh() {
        scheduler.ensureScheduled()
        val id = work().single().id

        scheduler.ensureScheduled()

        assertEquals(id, work().single().id)
    }

    @Test
    fun cancel_stopsTheRefreshes() {
        scheduler.ensureScheduled()

        scheduler.cancel()

        assertTrue(work().isEmpty())
    }
}
