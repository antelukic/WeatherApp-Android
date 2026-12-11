package com.lukic.weatherapp.core.ui.weather

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.core.ui.R
import com.lukic.weatherapp.core.ui.countryDisplayName
import java.util.Date
import java.util.TimeZone

/**
 * Place name and the local time of the last update. [locationName] replaces the provider's name (e.g. the
 * name the user searched for); the arrow after it marks the device's own location; [action] (e.g. a save
 * button) sits at the end of the header. Without [showName], only the update time is shown (the screen
 * shows the name elsewhere). [nameModifier] goes on the name, e.g. to share it with another screen.
 */
@Composable
internal fun LocationHeader(
    weather: CurrentWeather,
    modifier: Modifier = Modifier,
    nameModifier: Modifier = Modifier,
    locationName: String = weather.locationName,
    isCurrentLocation: Boolean = true,
    showName: Boolean = true,
    action: (@Composable () -> Unit)? = null,
) {
    val place = placeLabel(locationName, weather.countryCode)
    val dimensions = WeatherTheme.dimensions

    Row(
        modifier = modifier.padding(horizontal = dimensions.spacing.extraSmall, vertical = dimensions.spacing.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            if (showName) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
                ) {
                    PlaceName(place = place, modifier = nameModifier.weight(1f, fill = false))
                    if (isCurrentLocation) {
                        Icon(
                            painter = painterResource(WeatherIcons.Location),
                            contentDescription = null,
                            modifier = Modifier.size(dimensions.iconSize.medium),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            Text(
                text = updatedAtLabel(weather),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        action?.invoke()
    }
}

/**
 * "Updated 14:05": when [weather] was fetched, in the place's own time zone and the user's 12/24-hour setting.
 */
@Composable
fun updatedAtLabel(weather: CurrentWeather): String {
    val context = LocalContext.current
    val time = remember(context, weather.fetchedAt, weather.utcOffset) {
        DateFormat.getTimeFormat(context)
            .apply { timeZone = TimeZone.getTimeZone(weather.utcOffset) }
            .format(Date.from(weather.fetchedAt))
    }
    return stringResource(R.string.weather_updated_at, time)
}

/** A place's name as the heading of its weather, e.g. "Split, Croatia" (see [placeLabel]). */
@Composable
fun PlaceName(place: String, modifier: Modifier = Modifier) {
    Text(
        text = place,
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
        modifier = modifier.semantics { heading() },
    )
}

/**
 * "Split, Croatia", or whichever part is known. The provider sends an empty name for remote coordinates
 * (e.g. at sea) and may omit the country; with neither, a generic label keeps the heading meaningful.
 */
@Composable
fun placeLabel(locationName: String, countryCode: String?): String {
    val name = locationName.takeIf(String::isNotBlank)
    val country = countryCode?.let(::countryDisplayName)
    return when {
        name != null && country != null -> stringResource(R.string.weather_place_with_country, name, country)
        name != null -> name
        country != null -> country
        else -> stringResource(R.string.weather_place_unknown)
    }
}
