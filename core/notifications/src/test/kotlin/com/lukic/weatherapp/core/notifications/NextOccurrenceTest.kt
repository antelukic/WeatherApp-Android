package com.lukic.weatherapp.core.notifications

import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class NextOccurrenceTest {

    private val zagreb = ZoneId.of("Europe/Zagreb")

    private fun at(text: String) = ZonedDateTime.of(LocalDateTime.parse(text), zagreb)

    @Test
    fun `a time still ahead today is today`() {
        assertEquals(at("2026-12-09T07:00"), nextOccurrence(LocalTime.of(7, 0), at("2026-12-09T06:59")))
    }

    @Test
    fun `the time itself or a time already passed is tomorrow`() {
        assertEquals(at("2026-12-10T07:00"), nextOccurrence(LocalTime.of(7, 0), at("2026-12-09T07:00")))
        assertEquals(at("2026-12-10T07:00"), nextOccurrence(LocalTime.of(7, 0), at("2026-12-09T22:15")))
    }

    @Test
    fun `the clock time is kept across a daylight saving change`() {
        // Clocks go forward on 2026-03-29 in Zagreb, so that day is 23 hours long.
        val next = nextOccurrence(LocalTime.of(7, 0), at("2026-03-28T08:00"))

        assertEquals(at("2026-03-29T07:00"), next)
        assertEquals(LocalTime.of(7, 0), next.toLocalTime())
    }

    @Test
    fun `a time skipped by daylight saving moves to just after the change`() {
        // 02:30 doesn't exist on 2026-03-29 in Zagreb: clocks jump from 02:00 to 03:00.
        assertEquals(at("2026-03-29T03:30"), nextOccurrence(LocalTime.of(2, 30), at("2026-03-28T08:00")))
    }
}
