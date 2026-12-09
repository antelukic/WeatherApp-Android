package com.lukic.weatherapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme

/** A row of dots marking [currentPage] of [pageCount]; read by screen readers as [contentDescription]. */
@Composable
fun PagerIndicator(pageCount: Int, currentPage: Int, contentDescription: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.clearAndSetSemantics { this.contentDescription = contentDescription },
        horizontalArrangement = Arrangement.spacedBy(WeatherTheme.dimensions.spacing.small),
    ) {
        repeat(pageCount) { page ->
            Box(
                modifier = Modifier
                    .size(DOT_SIZE.dp)
                    .background(
                        color = if (page == currentPage) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                        shape = CircleShape,
                    ),
            )
        }
    }
}

private const val DOT_SIZE = 8
