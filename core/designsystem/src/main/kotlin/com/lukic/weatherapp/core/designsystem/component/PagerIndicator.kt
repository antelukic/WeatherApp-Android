package com.lukic.weatherapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import kotlin.math.roundToInt

/**
 * A row of dots with a highlighted one marking the current page of [pageCount]; read by screen readers as
 * [contentDescription]. [position] is the page shown, with the fraction of a swipe to the next one (e.g. 1.4 while
 * swiping from the second page to the third), so the highlighted dot slides along with the finger. It is read while
 * laying out, so swiping doesn't recompose the dots.
 */
@Composable
fun PagerIndicator(pageCount: Int, position: () -> Float, contentDescription: String, modifier: Modifier = Modifier) {
    val spacing = WeatherTheme.dimensions.spacing.small
    Box(modifier = modifier.clearAndSetSemantics { this.contentDescription = contentDescription }) {
        Row(horizontalArrangement = Arrangement.spacedBy(spacing)) {
            repeat(pageCount) {
                Dot(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
        Dot(
            color = MaterialTheme.colorScheme.primary,
            // Follows the layout direction, like the pages and the dots.
            modifier = Modifier.offset {
                // Kept on the dots when the pager is pulled past its first or last page.
                val page = position().coerceIn(0f, (pageCount - 1).coerceAtLeast(0).toFloat())
                IntOffset(x = ((DOT_SIZE.dp + spacing).toPx() * page).roundToInt(), y = 0)
            },
        )
    }
}

@Composable
private fun Dot(color: Color, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(DOT_SIZE.dp).background(color = color, shape = CircleShape))
}

private const val DOT_SIZE = 8
