package com.lukic.weatherapp.feature.search

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.SearchBarValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukic.weatherapp.core.designsystem.component.MessageState
import com.lukic.weatherapp.core.designsystem.component.MessageStateButton
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.location.City
import com.lukic.weatherapp.core.model.result.NetworkError
import com.lukic.weatherapp.core.ui.regionText
import com.lukic.weatherapp.core.ui.transition.sharedPlaceName

@Composable
internal fun SearchRoute(
    onBack: () -> Unit,
    onCityClick: (City) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(
        query = query,
        uiState = uiState,
        onQueryChange = { viewModel.onAction(SearchAction.QueryChange(it)) },
        onBack = onBack,
        onCityClick = { city ->
            viewModel.onAction(SearchAction.CityPick(city))
            onCityClick(city)
        },
        onRecentCityRemove = { viewModel.onAction(SearchAction.RecentCityRemove(it)) },
        onRecentCitiesClear = { viewModel.onAction(SearchAction.RecentCitiesClear) },
        onRetry = { viewModel.onAction(SearchAction.Retry) },
        modifier = modifier,
    )
}

/** Full-screen search: the field at the top, recent cities or results below. */
@OptIn(ExperimentalMaterial3Api::class) // SearchBarDefaults.InputField, SearchBarState
@Composable
internal fun SearchScreen(
    query: String,
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onBack: () -> Unit,
    onCityClick: (City) -> Unit,
    onRecentCityRemove: (City) -> Unit,
    onRecentCitiesClear: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    // The field's own state; starts from the saved query and reports every edit.
    val textFieldState = rememberTextFieldState(initialText = query)
    val searchBarState = rememberSearchBarState(initialValue = SearchBarValue.Expanded)
    val currentOnQueryChange by rememberUpdatedState(onQueryChange)
    LaunchedEffect(textFieldState) {
        snapshotFlow { textFieldState.text.toString() }.collect { currentOnQueryChange(it) }
    }
    // The screen exists to type a query: focus the field so the keyboard opens right away.
    LaunchedEffect(focusRequester) { focusRequester.requestFocus() }

    Scaffold(
        modifier = modifier,
        containerColor = SearchBarDefaults.colors().containerColor,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                SearchBarDefaults.InputField(
                    textFieldState = textFieldState,
                    searchBarState = searchBarState,
                    onSearch = { keyboard?.hide() },
                    modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                    placeholder = { Text(stringResource(R.string.search_placeholder)) },
                    leadingIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                painterResource(WeatherIcons.Back),
                                contentDescription = stringResource(R.string.search_back),
                            )
                        }
                    },
                    trailingIcon = {
                        if (textFieldState.text.isNotEmpty()) {
                            IconButton(onClick = { textFieldState.clearText() }) {
                                Icon(
                                    painterResource(WeatherIcons.Clear),
                                    contentDescription = stringResource(R.string.search_clear),
                                )
                            }
                        }
                    },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
    ) { innerPadding ->
        // The results replace one another as the user types. As a polite live region, screen readers read
        // out what took their place ("No cities found", "You're offline", the cities) without moving focus.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            when (val results = uiState.results) {
                SearchResults.Idle -> RecentCities(
                    cities = uiState.recentCities,
                    onCityClick = onCityClick,
                    onCityRemove = onRecentCityRemove,
                    onClear = onRecentCitiesClear,
                )

                SearchResults.Loading -> SearchLoading()

                is SearchResults.Found -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(results.cities, key = { it.coordinates.cacheKey }) { city ->
                        CityItem(city = city, onClick = { onCityClick(city) })
                    }
                }

                SearchResults.NoMatches -> MessageState(
                    icon = WeatherIcons.Search,
                    title = stringResource(R.string.search_no_results_title),
                    body = stringResource(R.string.search_no_results_body),
                )

                is SearchResults.Failed -> SearchFailed(error = results.error, onRetry = onRetry)
            }
        }
    }
}

@Composable
private fun RecentCities(
    cities: List<City>,
    onCityClick: (City) -> Unit,
    onCityRemove: (City) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimensions = WeatherTheme.dimensions
    if (cities.isEmpty()) {
        Text(
            text = stringResource(R.string.search_hint),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(dimensions.spacing.large),
        )
        return
    }
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item(key = "recent_title") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = dimensions.spacing.large, end = dimensions.spacing.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.search_recent_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                TextButton(onClick = onClear) { Text(stringResource(R.string.search_recent_clear_all)) }
            }
        }
        items(cities, key = { it.coordinates.cacheKey }) { city ->
            CityItem(
                city = city,
                onClick = { onCityClick(city) },
                leadingIcon = WeatherIcons.History,
                onRemove = { onCityRemove(city) },
            )
        }
    }
}

/** A city row: name, region and country; optionally an icon in front and a remove button. */
@Composable
private fun CityItem(
    city: City,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: Int? = null,
    onRemove: (() -> Unit)? = null,
) {
    val region = city.regionText()
    ListItem(
        onClick = onClick,
        modifier = modifier,
        leadingContent = leadingIcon?.let { icon -> { Icon(painterResource(icon), contentDescription = null) } },
        trailingContent = onRemove?.let { remove ->
            {
                IconButton(onClick = remove) {
                    Icon(
                        painterResource(WeatherIcons.Clear),
                        contentDescription = stringResource(R.string.search_recent_remove, city.name),
                    )
                }
            }
        },
        supportingContent = region?.let { { Text(it) } },
        colors = ListItemDefaults.colors(containerColor = SearchBarDefaults.colors().containerColor),
    ) {
        // Flies into the heading of the city screen this row opens.
        Text(text = city.name, modifier = Modifier.sharedPlaceName(city.coordinates))
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class) // LoadingIndicator
@Composable
private fun SearchLoading(modifier: Modifier = Modifier) {
    val description = stringResource(R.string.search_loading)
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        LoadingIndicator(modifier = Modifier.semantics { contentDescription = description })
    }
}

@Composable
private fun SearchFailed(error: NetworkError, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    val offline = error == NetworkError.NoInternet || error == NetworkError.Timeout
    MessageState(
        icon = WeatherIcons.Offline,
        title = stringResource(
            if (offline) R.string.search_error_offline_title else R.string.search_error_generic_title,
        ),
        body = stringResource(if (offline) R.string.search_error_offline_body else R.string.search_error_generic_body),
        modifier = modifier,
    ) {
        MessageStateButton(stringResource(R.string.search_retry), onRetry)
    }
}
