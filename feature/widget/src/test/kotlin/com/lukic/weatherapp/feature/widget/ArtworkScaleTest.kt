package com.lukic.weatherapp.feature.widget

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArtworkScaleTest {

    // A 1080 x 2400 phone.
    private val phoneCap = 6L * 1080 * 2400

    @Test
    fun `on a phone it is the screen density, at most twice the dp size`() {
        assertEquals(2f, artworkScale(DpSize(375.dp, 200.dp), density = 2.625f, memoryCapBytes = phoneCap))
        assertEquals(1.5f, artworkScale(DpSize(375.dp, 200.dp), density = 1.5f, memoryCapBytes = phoneCap))
    }

    @Test
    fun `a widget filling a large screen stays within half the cap for both orientations`() {
        val size = DpSize(1200.dp, 800.dp)
        val cap = 6L * 2560 * 1600

        val scale = artworkScale(size, density = 2f, memoryCapBytes = cap)

        val bytes = 2 * (size.width.value * scale) * (size.height.value * scale) * 4
        assertTrue(scale < 2f)
        assertTrue(bytes <= cap / 2 + 1)
    }

    @Test
    fun `a zero size widget doesn't divide by zero`() {
        assertEquals(2f, artworkScale(DpSize(0.dp, 0.dp), density = 2f, memoryCapBytes = phoneCap))
    }
}
