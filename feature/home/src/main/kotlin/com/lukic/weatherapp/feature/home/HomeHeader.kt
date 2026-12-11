package com.lukic.weatherapp.feature.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TopAppBarState
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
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
import androidx.compose.ui.unit.dp
import com.lukic.weatherapp.core.designsystem.component.PagerIndicator
import com.lukic.weatherapp.core.designsystem.component.SearchBarButton
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import kotlin.math.roundToInt

/**
 * Home's top bar: the shown place's name, a search bar below it (with settings at its end) and the page dots, whose
 * highlighted dot follows [pagePosition] (the page shown, with the fraction of a swipe in progress).
 * Scrolling the weather up collapses the search bar into search and settings buttons next to the name; the bar
 * always settles fully expanded or fully collapsed ([scrollBehavior] snaps it).
 */
@OptIn(ExperimentalMaterial3Api::class) // TopAppBarScrollBehavior, SearchBarDefaults
@Composable
internal fun HomeHeader(
    title: String,
    isCurrentLocation: Boolean,
    pageCount: Int,
    currentPage: Int,
    pagePosition: () -> Float,
    scrollBehavior: TopAppBarScrollBehavior,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = WeatherTheme.dimensions
    val state = scrollBehavior.state
    // The search bar and its gap above are what collapses.
    val collapsibleHeight = SearchBarDefaults.InputFieldHeight + dimensions.spacing.small
    val collapsiblePx = with(LocalDensity.current) { collapsibleHeight.toPx() }
    SideEffect {
        if (state.heightOffsetLimit != -collapsiblePx) state.heightOffsetLimit = -collapsiblePx
    }
    // Switches which of the two controls can be used halfway, without recomposing on every scrolled pixel.
    val collapsed by remember(state) { computedStateOf { state.collapsedFraction > HALFWAY } }

    Surface(modifier = modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.surface) {
        // As wide as the weather below on large screens, so the name lines up with it.
        Box(contentAlignment = Alignment.TopCenter) {
            HeaderContent(
                title = title,
                isCurrentLocation = isCurrentLocation,
                pageCount = pageCount,
                currentPage = currentPage,
                pagePosition = pagePosition,
                state = state,
                collapsed = collapsed,
                onSearchClick = onSearchClick,
                onSettingsClick = onSettingsClick,
                modifier = Modifier
                    .statusBarsPadding()
                    .widthIn(max = dimensions.maxContentWidth)
                    .fillMaxWidth(),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class) // TopAppBarState
@Composable
private fun HeaderContent(
    title: String,
    isCurrentLocation: Boolean,
    pageCount: Int,
    currentPage: Int,
    pagePosition: () -> Float,
    state: TopAppBarState,
    collapsed: Boolean,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = WeatherTheme.dimensions
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = TITLE_ROW_HEIGHT.dp)
                .padding(start = dimensions.spacing.extraLarge, end = dimensions.spacing.large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
        ) {
            HeaderTitle(title = title, isCurrentLocation = isCurrentLocation, modifier = Modifier.weight(1f))
            CollapsedActions(
                enabled = collapsed,
                onSearchClick = onSearchClick,
                onSettingsClick = onSettingsClick,
                modifier = Modifier
                    .clipToBounds()
                    // Take room from the title only as they come in, sliding in from the end; the expanded
                    // title has the whole row.
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints.copy(minWidth = 0))
                        val width = (placeable.width * state.collapsedFraction).roundToInt()
                        layout(width, placeable.height) { placeable.placeRelative(0, 0) }
                    }
                    // Fade in over the second half of the collapse, as the search bar is gone.
                    .graphicsLayer { alpha = ((state.collapsedFraction - HALFWAY) / HALFWAY).coerceIn(0f, 1f) },
            )
        }
        HeaderSearchBar(
            enabled = !collapsed,
            onSearchClick = onSearchClick,
            onSettingsClick = onSettingsClick,
            modifier = Modifier
                .clipToBounds()
                // Takes only the part of its height that isn't collapsed yet, sliding up under the title.
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val height = (placeable.height + state.heightOffset).roundToInt().coerceAtLeast(0)
                    layout(placeable.width, height) { placeable.placeRelative(0, height - placeable.height) }
                }
                .graphicsLayer { alpha = (1f - state.collapsedFraction / HALFWAY).coerceIn(0f, 1f) }
                .padding(
                    start = dimensions.spacing.large,
                    end = dimensions.spacing.large,
                    top = dimensions.spacing.small,
                ),
        )
        if (pageCount > 1) {
            PagerIndicator(
                pageCount = pageCount,
                position = pagePosition,
                contentDescription = stringResource(R.string.home_page_indicator, currentPage + 1, pageCount),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = dimensions.spacing.medium),
            )
        }
        // Separates the bar from the weather scrolled under it.
        HorizontalDivider(
            modifier = Modifier
                .padding(top = dimensions.spacing.medium)
                .graphicsLayer { alpha = state.collapsedFraction },
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

/** The place's name on one line (long names end with "…"), cross-fading when another page is swiped to. */
@Composable
private fun HeaderTitle(title: String, isCurrentLocation: Boolean, modifier: Modifier = Modifier) {
    val dimensions = WeatherTheme.dimensions
    AnimatedContent(
        targetState = title to isCurrentLocation,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        contentAlignment = Alignment.CenterStart,
        label = "home title",
        modifier = modifier,
    ) { (shownTitle, current) ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
        ) {
            Text(
                text = shownTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f, fill = false)
                    .semantics { heading() },
            )
            if (current) {
                Icon(
                    painter = painterResource(WeatherIcons.Location),
                    contentDescription = stringResource(R.string.home_current_location),
                    modifier = Modifier.size(dimensions.iconSize.medium),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/** Search and settings as round buttons, shown once the search bar has collapsed. */
@Composable
private fun CollapsedActions(
    enabled: Boolean,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = IconButtonDefaults.filledTonalIconButtonColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    )
    Row(
        // Hidden from screen readers while the search bar offers the same actions.
        modifier = if (enabled) modifier else modifier.clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(WeatherTheme.dimensions.spacing.small),
    ) {
        FilledTonalIconButton(onClick = onSearchClick, enabled = enabled, colors = colors) {
            Icon(painterResource(WeatherIcons.Search), contentDescription = stringResource(R.string.home_search))
        }
        FilledTonalIconButton(onClick = onSettingsClick, enabled = enabled, colors = colors) {
            Icon(painterResource(WeatherIcons.Settings), contentDescription = stringResource(R.string.home_settings))
        }
    }
}

/** The search bar, with settings after a short divider at its end. */
@Composable
private fun HeaderSearchBar(
    enabled: Boolean,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SearchBarButton(
        text = stringResource(R.string.home_search),
        onClick = onSearchClick,
        enabled = enabled,
        // Hidden from screen readers once collapsed, while the buttons next to the title offer the same actions.
        modifier = if (enabled) modifier else modifier.clearAndSetSemantics {},
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VerticalDivider(
                    modifier = Modifier.height(DIVIDER_HEIGHT.dp),
                    color = MaterialTheme.colorScheme.outline,
                )
                IconButton(onClick = onSettingsClick, enabled = enabled) {
                    Icon(
                        painter = painterResource(WeatherIcons.Settings),
                        contentDescription = stringResource(R.string.home_settings),
                    )
                }
            }
        },
    )
}

/** Collapse progress where the search bar has faded out and the round buttons take over. */
private const val HALFWAY = .5f
private const val TITLE_ROW_HEIGHT = 64

/** Shorter than the bar, so it doesn't reach its top and bottom edges. */
private const val DIVIDER_HEIGHT = 24
