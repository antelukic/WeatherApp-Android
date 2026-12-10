package com.lukic.weatherapp.feature.widget

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/** The widget's layouts, picked by its width and height. */
internal enum class WidgetLayout {
    /** Place and temperature. */
    Small,

    /** Adds the condition and today's range. */
    Medium,

    /** Adds the coming hours. */
    Large,
    ;

    companion object {
        fun of(size: DpSize): WidgetLayout = when {
            size.width < MEDIUM_MIN_WIDTH -> Small
            size.height < LARGE_MIN_HEIGHT -> Medium
            else -> Large
        }

        private val MEDIUM_MIN_WIDTH = 200.dp

        // A 4 x 2 widget is about 200dp tall on phones, a 4 x 3 one about 300dp.
        private val LARGE_MIN_HEIGHT = 250.dp
    }
}
