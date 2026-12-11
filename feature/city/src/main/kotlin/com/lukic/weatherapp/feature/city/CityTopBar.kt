package com.lukic.weatherapp.feature.city

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import kotlin.math.roundToInt

/**
 * The city screen's top bar: back, the [place]'s name with [updatedAt] (e.g. "Updated 14:05") under it, and
 * [actions] at the end. Scrolling the weather up collapses it to one line: the update time folds away under the
 * name, which shrinks to the size of a regular title. The bar always settles fully expanded or fully collapsed
 * ([scrollBehavior] snaps it). [nameModifier] goes on the name, e.g. to share it with another screen.
 */
@OptIn(ExperimentalMaterial3Api::class) // TopAppBarScrollBehavior
@Composable
internal fun CityTopBar(
    place: String,
    updatedAt: String?,
    scrollBehavior: TopAppBarScrollBehavior,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    nameModifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val dimensions = WeatherTheme.dimensions
    val typography = MaterialTheme.typography
    val expandedNameStyle = typography.headlineSmall
    val collapsedNameStyle = typography.titleLarge
    val updatedAtStyle = typography.bodyMedium
    val nameScale = collapsedNameStyle.fontSize.value / expandedNameStyle.fontSize.value

    val density = LocalDensity.current
    // Sized from the text's line heights, so the bar grows with the user's font size.
    val collapsedHeightPx: Float
    val collapsiblePx: Float
    with(density) {
        collapsedHeightPx = maxOf(
            COLLAPSED_HEIGHT.dp.toPx(),
            collapsedNameStyle.lineHeight.toPx() + 2 * dimensions.spacing.small.toPx(),
        )
        // What folds away: the update line and the part of the name that shrinks.
        collapsiblePx = expandedNameStyle.lineHeight.toPx() * (1 - nameScale) +
            if (updatedAt != null) updatedAtStyle.lineHeight.toPx() else 0f
    }
    val state = scrollBehavior.state
    SideEffect {
        if (state.heightOffsetLimit != -collapsiblePx) state.heightOffsetLimit = -collapsiblePx
    }
    // Hides the folded update time from screen readers, without recomposing on every scrolled pixel.
    val collapsed by remember(state) { computedStateOf { state.collapsedFraction > HALFWAY } }

    Surface(modifier = modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface) {
        // As wide as the weather below on large screens, so the name lines up with it.
        Box(contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier
                    .statusBarsPadding()
                    .widthIn(max = dimensions.maxContentWidth)
                    .fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        // As tall as what is left of the collapsible part, read while laying out (not composing).
                        .layout { measurable, constraints ->
                            val height = (collapsedHeightPx + collapsiblePx + state.heightOffset).roundToInt()
                            val placeable = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
                            layout(placeable.width, placeable.height) { placeable.placeRelative(0, 0) }
                        }
                        .padding(horizontal = dimensions.spacing.extraSmall),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.extraSmall),
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(WeatherIcons.Back),
                            contentDescription = stringResource(R.string.city_back),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = place,
                            style = expandedNameStyle,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = nameModifier
                                .scaled { 1f - (1f - nameScale) * state.collapsedFraction }
                                .semantics { heading() },
                        )
                        if (updatedAt != null) {
                            UpdatedAt(text = updatedAt, state = state, hidden = collapsed)
                        }
                    }
                    actions()
                }
                // Separates the collapsed bar from the weather scrolled under it.
                HorizontalDivider(
                    modifier = Modifier.graphicsLayer { alpha = state.collapsedFraction },
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
        }
    }
}

/** The time of the last update, folding up under the name and fading out over the first half of the collapse. */
@OptIn(ExperimentalMaterial3Api::class) // TopAppBarState
@Composable
private fun UpdatedAt(text: String, state: TopAppBarState, hidden: Boolean) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .then(if (hidden) Modifier.clearAndSetSemantics {} else Modifier)
            .clipToBounds()
            .layout { measurable, constraints ->
                val placeable = measurable.measure(constraints)
                val height = (placeable.height * (1 - state.collapsedFraction)).roundToInt()
                layout(placeable.width, height) { placeable.placeRelative(0, 0) }
            }
            .graphicsLayer { alpha = (1f - state.collapsedFraction / HALFWAY).coerceIn(0f, 1f) },
    )
}

/**
 * Draws and sizes the content at [scale] from its start edge, read while laying out. The content is measured as if
 * it had the unscaled width, so a long name still ends with "…" at the bar's end.
 */
private fun Modifier.scaled(scale: () -> Float): Modifier = layout { measurable, constraints ->
    val factor = scale()
    val maxWidth = when {
        constraints.hasBoundedWidth -> (constraints.maxWidth / factor).roundToInt()
        else -> constraints.maxWidth
    }
    val placeable = measurable.measure(constraints.copy(minWidth = 0, maxWidth = maxWidth))
    val origin = if (layoutDirection == LayoutDirection.Ltr) TransformOrigin(0f, 0f) else TransformOrigin(1f, 0f)
    layout((placeable.width * factor).roundToInt(), (placeable.height * factor).roundToInt()) {
        placeable.placeRelativeWithLayer(0, 0) {
            scaleX = factor
            scaleY = factor
            transformOrigin = origin
        }
    }
}

/** Collapse progress where the update time has faded out. */
private const val HALFWAY = .5f

/** Material's small top app bar height. */
private const val COLLAPSED_HEIGHT = 64
