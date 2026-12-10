package com.lukic.weatherapp.core.notifications

import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RunMorningSummaryTest {

    private val deadline = Instant.parse("2026-12-09T08:00:00Z")
    private val beforeDeadline = Instant.parse("2026-12-09T06:10:00Z")

    @Test
    fun `a sent or skipped summary is done`() = runTest {
        assertEquals(RunOutcome.Done, runMorningSummary(deadline, { beforeDeadline }) { SendResult.Sent })
        assertEquals(RunOutcome.Done, runMorningSummary(deadline, { beforeDeadline }) { SendResult.Skipped })
    }

    @Test
    fun `a failed download is retried while there's time`() = runTest {
        assertEquals(RunOutcome.Retry, runMorningSummary(deadline, { beforeDeadline }) { SendResult.Failed })
    }

    @Test
    fun `a failed download that ends after the deadline gives up for the day`() = runTest {
        var now = beforeDeadline
        val outcome = runMorningSummary(deadline, { now }) {
            now = deadline
            SendResult.Failed
        }

        assertEquals(RunOutcome.Done, outcome)
    }

    @Test
    fun `a run starting after the deadline sends nothing`() = runTest {
        var sent = false
        val outcome = runMorningSummary(deadline, { deadline.plusSeconds(1) }) {
            sent = true
            SendResult.Sent
        }

        assertEquals(RunOutcome.Done, outcome)
        assertFalse(sent)
    }
}
