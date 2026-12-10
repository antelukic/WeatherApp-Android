package com.lukic.weatherapp.core.ui.weather

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.units.UnitPreferences
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.model.weather.Forecast
import com.lukic.weatherapp.core.ui.R

/**
 * A location's weather as a pull-to-refresh list: header, current conditions, forecast (when one is
 * available) and detail tiles. Shared by every screen that shows weather. [locationName] overrides the
 * provider's place name; [isCurrentLocation] marks the device's own location in the header; [headerAction]
 * (e.g. a save button) sits at the end of the header. Hosts that show the place's name themselves turn off
 * [showLocationName]; [locationNameModifier] goes on the shown name.
 * [nestedScrollConnection] sees the list's scrolling before pull-to-refresh does, so a
 * collapsing bar above expands before a refresh starts.
 */
@OptIn(ExperimentalMaterial3Api::class) // PullToRefreshBox
@Composable
fun WeatherContent(
    weather: CurrentWeather,
    forecast: Forecast?,
    units: UnitPreferences,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    locationNameModifier: Modifier = Modifier,
    locationName: String = weather.locationName,
    isCurrentLocation: Boolean = true,
    headerAction: (@Composable () -> Unit)? = null,
    showLocationName: Boolean = true,
    nestedScrollConnection: NestedScrollConnection? = null,
) {
    val details = weatherDetails(weather, units)
    val dimensions = WeatherTheme.dimensions
    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = modifier.fillMaxSize().padding(top = contentPadding.calculateTopPadding()),
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = DETAIL_TILE_MIN_WIDTH.dp),
            // Keep line lengths and the hero card readable on large screens.
            modifier = Modifier
                .then(if (nestedScrollConnection != null) Modifier.nestedScroll(nestedScrollConnection) else Modifier)
                .fillMaxHeight()
                .widthIn(max = dimensions.maxContentWidth)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(
                start = dimensions.spacing.large,
                end = dimensions.spacing.large,
                top = dimensions.spacing.small,
                bottom = dimensions.spacing.large + contentPadding.calculateBottomPadding(),
            ),
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
            verticalArrangement = Arrangement.spacedBy(dimensions.spacing.medium),
        ) {
            item(key = "header", contentType = ContentType.HEADER, span = { GridItemSpan(maxLineSpan) }) {
                LocationHeader(
                    weather = weather,
                    locationName = locationName,
                    isCurrentLocation = isCurrentLocation,
                    showName = showLocationName,
                    nameModifier = locationNameModifier,
                    action = headerAction,
                )
            }
            item(key = "current", contentType = ContentType.CURRENT, span = { GridItemSpan(maxLineSpan) }) {
                CurrentConditionsCard(weather = weather, units = units)
            }
            forecast?.let { forecast ->
                if (forecast.hourly.isNotEmpty()) {
                    item(key = "hourly_title", contentType = ContentType.TITLE, span = { GridItemSpan(maxLineSpan) }) {
                        SectionTitle(text = stringResource(R.string.weather_forecast_hourly_title))
                    }
                    item(key = "hourly", contentType = ContentType.HOURLY, span = { GridItemSpan(maxLineSpan) }) {
                        HourlyForecastCard(
                            hourly = forecast.hourly,
                            utcOffset = forecast.utcOffset,
                            units = units,
                        )
                    }
                }
                if (forecast.daily.isNotEmpty()) {
                    item(key = "daily_title", contentType = ContentType.TITLE, span = { GridItemSpan(maxLineSpan) }) {
                        SectionTitle(text = stringResource(R.string.weather_forecast_daily_title))
                    }
                    item(key = "daily", contentType = ContentType.DAILY, span = { GridItemSpan(maxLineSpan) }) {
                        DailyForecastCard(daily = forecast.daily, units = units)
                    }
                }
            }
            item(key = "details_title", contentType = ContentType.TITLE, span = { GridItemSpan(maxLineSpan) }) {
                SectionTitle(text = stringResource(R.string.weather_details_title))
            }
            items(details, key = WeatherDetail::key, contentType = { ContentType.DETAIL }) { detail ->
                WeatherDetailTile(detail = detail)
            }
        }
    }
}

/** Item kinds of the weather list, so scrolling reuses an item's composition for another of the same kind. */
private enum class ContentType { HEADER, CURRENT, TITLE, HOURLY, DAILY, DETAIL }

/** Narrowest a detail tile may get before the grid drops a column. */
private const val DETAIL_TILE_MIN_WIDTH = 160

/**
 * [place]'s name exactly where [WeatherContent] shows it, for a screen whose weather isn't there yet (loading, or
 * failed); [content] (e.g. [WeatherLoading]) fills the space below. So the name stays put once the weather comes in.
 * [nameModifier] goes on the name, e.g. to share it with another screen.
 */
@Composable
fun WeatherPlaceHeading(
    place: String,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
    nameModifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val dimensions = WeatherTheme.dimensions
    Column(modifier = modifier.fillMaxSize().padding(contentPadding)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentWidth()
                .widthIn(max = dimensions.maxContentWidth)
                .fillMaxWidth()
                // The list's padding plus the header's own.
                .padding(
                    horizontal = dimensions.spacing.large + dimensions.spacing.extraSmall,
                    vertical = dimensions.spacing.small + dimensions.spacing.small,
                ),
        ) {
            PlaceName(place = place, modifier = nameModifier)
        }
        content()
    }
}
