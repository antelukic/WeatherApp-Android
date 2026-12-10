package com.lukic.weatherapp.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme

/**
 * Looks like a collapsed Material 3 search bar and opens search when tapped. For screens where the search
 * itself happens on a separate screen. [trailingContent] (e.g. an icon button) sits at the end of the bar and
 * handles its own clicks. A disabled bar ignores taps (e.g. while hidden by a collapsing header).
 */
@OptIn(ExperimentalMaterial3Api::class) // SearchBarDefaults
@Composable
fun SearchBarButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val dimensions = WeatherTheme.dimensions
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(SearchBarDefaults.InputFieldHeight),
        shape = SearchBarDefaults.inputFieldShape,
        color = SearchBarDefaults.colors().containerColor,
    ) {
        Row(
            // An icon button brings its own touch padding, so the bar's end padding is smaller next to it.
            modifier = Modifier.padding(
                start = dimensions.spacing.large,
                end = if (trailingContent != null) dimensions.spacing.extraSmall else dimensions.spacing.large,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.large),
        ) {
            Icon(painter = painterResource(WeatherIcons.Search), contentDescription = null)
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            trailingContent?.invoke()
        }
    }
}
