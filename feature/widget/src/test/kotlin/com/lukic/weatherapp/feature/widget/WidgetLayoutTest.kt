package com.lukic.weatherapp.feature.widget

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class WidgetLayoutTest {

    @Test
    fun `narrow widgets are small, whatever their height`() {
        assertEquals(WidgetLayout.Small, WidgetLayout.of(DpSize(160.dp, 160.dp)))
        assertEquals(WidgetLayout.Small, WidgetLayout.of(DpSize(199.dp, 400.dp)))
    }

    @Test
    fun `wide widgets are medium, and large once tall enough for the hours`() {
        assertEquals(WidgetLayout.Medium, WidgetLayout.of(DpSize(200.dp, 110.dp)))
        assertEquals(WidgetLayout.Medium, WidgetLayout.of(DpSize(375.dp, 203.dp)))
        assertEquals(WidgetLayout.Large, WidgetLayout.of(DpSize(375.dp, 250.dp)))
    }
}
