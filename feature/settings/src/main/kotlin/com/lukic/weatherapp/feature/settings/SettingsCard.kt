package com.lukic.weatherapp.feature.settings

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme

/** A section's rows on one rounded card, with short dividers between them that don't reach the card's sides. */
@Composable
internal fun SettingsCard(rows: List<@Composable () -> Unit>, modifier: Modifier = Modifier) {
    val spacing = WeatherTheme.dimensions.spacing
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = spacing.large),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column {
            rows.forEachIndexed { index, row ->
                if (index > 0) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = spacing.large),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
                row()
            }
        }
    }
}

/**
 * Colors of the rows on a [SettingsCard]: the card shows through, and a switched-on row looks like any other row,
 * as the switch already shows its state.
 */
@Composable
internal fun settingsRowColors(): ListItemColors {
    val colors = MaterialTheme.colorScheme
    val defaults = ListItemDefaults.colors()
    // Shared by every row; made again only when the theme changes.
    return remember(colors, defaults) {
        defaults.copy(
            containerColor = Color.Transparent,
            leadingContentColor = colors.onSurface,
            trailingContentColor = colors.onSurfaceVariant,
            disabledContainerColor = Color.Transparent,
            selectedContainerColor = Color.Transparent,
            selectedContentColor = colors.onSurface,
            selectedLeadingContentColor = colors.onSurface,
            selectedTrailingContentColor = colors.onSurfaceVariant,
            selectedSupportingContentColor = colors.onSurfaceVariant,
        )
    }
}

/**
 * Where a row's title starts inside a [SettingsCard]: the row's 16dp start padding, its 24dp icon and the 12dp gap
 * after it (Material 3 list item spacing). A note under a row starts here too.
 */
internal val SettingsRowTextInset = 52.dp

/** The icon at the start of a row; decorative, as the row's title says what it is. */
@Composable
internal fun SettingsRowIcon(@DrawableRes icon: Int) {
    Icon(painterResource(icon), contentDescription = null)
}

@Composable
internal fun SectionHeader(text: String) {
    val spacing = WeatherTheme.dimensions.spacing
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(horizontal = spacing.extraLarge)
            .padding(top = spacing.extraLarge, bottom = spacing.medium)
            .semantics { heading() },
    )
}
