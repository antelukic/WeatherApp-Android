package com.lukic.weatherapp.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.Until

/** The app under test; this module's build file passes its application id to the instrumentation. */
internal val targetPackage: String =
    requireNotNull(InstrumentationRegistry.getArguments().getString("targetAppId")) {
        "targetAppId is missing; run through Gradle (./gradlew :app:generateBaselineProfile)."
    }

/** Starts from the launcher with location access granted, so the weather loads instead of the permission prompt. */
internal fun MacrobenchmarkScope.prepare() {
    device.executeShellCommand("pm grant $packageName android.permission.ACCESS_COARSE_LOCATION")
    pressHome()
}

/**
 * Opens the app on the current location's weather, as most launches go. Fails when the weather doesn't show,
 * rather than recording a profile of the loading or error screen.
 */
internal fun MacrobenchmarkScope.startOnCurrentWeather() {
    startActivityAndWait()
    // The forecast sections appear once the weather has loaded.
    check(device.wait(Until.hasObject(By.text("Next 24 hours")), WEATHER_TIMEOUT_MS)) {
        "The weather didn't load. The device needs a location, internet access and English as its language."
    }
}

/** Scrolls the home screen's forecast and details down and back up. */
internal fun MacrobenchmarkScope.scrollHome() {
    val x = device.displayWidth / 2
    val top = device.displayHeight / SWIPE_TOP_DIVISOR
    val bottom = device.displayHeight * SWIPE_BOTTOM_NUMERATOR / SWIPE_BOTTOM_DENOMINATOR
    repeat(SCROLLS) { device.swipe(x, bottom, x, top, SWIPE_STEPS) }
    device.waitForIdle()
    repeat(SCROLLS) { device.swipe(x, top, x, bottom, SWIPE_STEPS) }
    device.waitForIdle()
}

private const val WEATHER_TIMEOUT_MS = 15_000L
private const val SCROLLS = 3
private const val SWIPE_STEPS = 20
private const val SWIPE_TOP_DIVISOR = 4
private const val SWIPE_BOTTOM_NUMERATOR = 3
private const val SWIPE_BOTTOM_DENOMINATOR = 4
