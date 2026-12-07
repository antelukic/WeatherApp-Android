package com.lukic.weatherapp.core.data.location

import java.time.Duration

/**
 * Whether a location fix is no older than [maxAge].
 *
 * Both times are on the monotonic elapsed-realtime clock (`Location.elapsedRealtimeNanos`,
 * `SystemClock.elapsedRealtimeNanos()`), so changing the wall clock or time zone can't make an old fix look fresh.
 */
internal fun isWithinMaxAge(fixElapsedRealtimeNanos: Long, nowElapsedRealtimeNanos: Long, maxAge: Duration): Boolean =
    nowElapsedRealtimeNanos - fixElapsedRealtimeNanos <= maxAge.toNanos()
