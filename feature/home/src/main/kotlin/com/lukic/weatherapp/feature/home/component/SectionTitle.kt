package com.lukic.weatherapp.feature.home.component

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme

/** Heading above a section of the home screen. */
@Composable
internal fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    val dimensions = WeatherTheme.dimensions
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = modifier
            .padding(top = dimensions.spacing.medium, start = dimensions.spacing.extraSmall)
            .semantics { heading() },
    )
}
