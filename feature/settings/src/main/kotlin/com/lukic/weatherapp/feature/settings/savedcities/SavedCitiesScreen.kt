package com.lukic.weatherapp.feature.settings.savedcities

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukic.weatherapp.core.designsystem.component.MessageState
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.ui.regionText
import com.lukic.weatherapp.feature.settings.R

@Composable
internal fun SavedCitiesRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedCitiesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SavedCitiesScreen(uiState = uiState, onBack = onBack, onAction = viewModel::onAction, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class) // TopAppBar
@Composable
internal fun SavedCitiesScreen(
    uiState: SavedCitiesUiState,
    onBack: () -> Unit,
    onAction: (SavedCitiesAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    (uiState as? SavedCitiesUiState.Success)?.removed?.let { removed ->
        UndoSnackbar(removed = removed, snackbarHostState = snackbarHostState, onAction = onAction)
    }
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_saved_cities)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(WeatherIcons.Back),
                            contentDescription = stringResource(R.string.settings_back),
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        // The saved cities are read within milliseconds, so nothing is shown while loading.
        when {
            uiState !is SavedCitiesUiState.Success -> Unit

            uiState.cities.isEmpty() -> MessageState(
                icon = WeatherIcons.Save,
                title = stringResource(R.string.saved_cities_empty_title),
                body = stringResource(R.string.saved_cities_empty_body),
                modifier = Modifier.padding(innerPadding),
            )

            else -> SavedCityList(cities = uiState.cities, onAction = onAction, contentPadding = innerPadding)
        }
    }
}

/** Offers to undo [removed]; when the snackbar goes away without undo, the removal is final. */
@Composable
private fun UndoSnackbar(
    removed: RemovedCity,
    snackbarHostState: SnackbarHostState,
    onAction: (SavedCitiesAction) -> Unit,
) {
    val message = stringResource(R.string.saved_cities_removed, removed.city.name)
    val undo = stringResource(R.string.saved_cities_undo)
    val currentOnAction by rememberUpdatedState(onAction)
    // A newer removal replaces this one, which cancels its snackbar.
    LaunchedEffect(removed) {
        val result = snackbarHostState.showSnackbar(message, actionLabel = undo, duration = SnackbarDuration.Short)
        currentOnAction(
            if (result == SnackbarResult.ActionPerformed) SavedCitiesAction.Undo else SavedCitiesAction.DismissUndo,
        )
    }
}

/**
 * The saved cities in the order of home's pages. A lazy list despite at most 10 rows: it animates the rows that
 * make room for a dragged row, and fades out removed ones.
 */
@Composable
private fun SavedCityList(cities: List<City>, onAction: (SavedCitiesAction) -> Unit, contentPadding: PaddingValues) {
    val reorderState = rememberReorderState(cities) { city, toIndex -> onAction(SavedCitiesAction.Move(city, toIndex)) }
    val order = reorderState.order(cities)
    val haptics = LocalHapticFeedback.current
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            // Centered and width-limited, so rows stay readable on large screens.
            .wrapContentWidth()
            .widthIn(max = WeatherTheme.dimensions.maxContentWidth),
        contentPadding = contentPadding,
    ) {
        itemsIndexed(order, key = { _, city -> city.coordinates.cacheKey }, contentType = { _, _ -> CITY_ROW }) {
                index,
                city,
            ->
            SavedCityRow(
                city = city,
                index = index,
                lastIndex = order.lastIndex,
                reorderState = reorderState,
                haptics = haptics,
                onAction = onAction,
            )
        }
    }
}

@Composable
private fun LazyItemScope.SavedCityRow(
    city: City,
    index: Int,
    lastIndex: Int,
    reorderState: ReorderState<City>,
    haptics: HapticFeedback,
    onAction: (SavedCitiesAction) -> Unit,
) {
    val isLifted = reorderState.isLifted(city)
    val moveUp = stringResource(R.string.saved_cities_move_up)
    val moveDown = stringResource(R.string.saved_cities_move_down)
    val region = city.regionText()
    ListItem(
        modifier = Modifier
            // The lifted row follows the finger, then settles, itself; the others animate into their new places.
            .animateItem(placementSpec = if (isLifted) null else MaterialTheme.motionScheme.defaultSpatialSpec())
            .zIndex(if (isLifted) 1f else 0f)
            .graphicsLayer {
                translationY = if (isLifted) reorderState.dragOffset else 0f
                shadowElevation = if (isLifted) LIFTED_ELEVATION.toPx() else 0f
            }
            .onSizeChanged { reorderState.onItemSized(city, it.height) }
            // A long press anywhere on the row lifts it too, not only the handle.
            .dragToReorder(reorderState, city, haptics, afterLongPress = true)
            // Read as one item. Dragging needs sight and precise touch, so screen reader users move a row one
            // place at a time instead.
            .semantics(mergeDescendants = true) {
                customActions = listOfNotNull(
                    CustomAccessibilityAction(moveUp) {
                        onAction(SavedCitiesAction.Move(city, index - 1))
                        true
                    }
                        .takeIf { index > 0 },
                    CustomAccessibilityAction(moveDown) {
                        onAction(SavedCitiesAction.Move(city, index + 1))
                        true
                    }
                        .takeIf { index < lastIndex },
                )
            },
        supportingContent = region?.let { { Text(it) } },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onAction(SavedCitiesAction.Remove(city)) }) {
                    Icon(
                        painterResource(WeatherIcons.Delete),
                        contentDescription = stringResource(R.string.saved_cities_remove, city.name),
                    )
                }
                Icon(
                    painterResource(WeatherIcons.DragHandle),
                    // The row's move actions replace the handle for screen readers.
                    contentDescription = null,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .dragToReorder(reorderState, city, haptics),
                )
            }
        },
        colors = if (isLifted) {
            ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
        } else {
            ListItemDefaults.colors()
        },
    ) {
        Text(city.name)
    }
}

private const val CITY_ROW = "city"
private val LIFTED_ELEVATION = 8.dp
