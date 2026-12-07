package com.lukic.weatherapp.feature.home.component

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
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.weather.CurrentWeather
import com.lukic.weatherapp.feature.home.R
import java.util.Date
import java.util.IllformedLocaleException
import java.util.Locale
import java.util.TimeZone

/** Place name and the local time of the last update. */
@Composable
internal fun LocationHeader(weather: CurrentWeather, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val updatedAt = remember(weather.fetchedAt, weather.utcOffset) {
        // Respects the user's 12/24-hour setting; rendered in the location's own time zone.
        DateFormat.getTimeFormat(context)
            .apply { timeZone = TimeZone.getTimeZone(weather.utcOffset) }
            .format(Date.from(weather.fetchedAt))
    }
    val place = placeLabel(weather)
    val dimensions = WeatherTheme.dimensions

    Column(
        modifier = modifier.padding(horizontal = dimensions.spacing.extraSmall, vertical = dimensions.spacing.small),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(dimensions.spacing.small),
        ) {
            Icon(
                painter = painterResource(WeatherIcons.Location),
                contentDescription = null,
                modifier = Modifier.size(dimensions.iconSize.medium),
                tint = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = place,
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() },
            )
        }
        Text(
            text = stringResource(R.string.home_updated_at, updatedAt),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            // Aligns with the place name: icon width plus the gap after it.
            modifier = Modifier.padding(start = dimensions.iconSize.medium + dimensions.spacing.small),
        )
    }
}

/**
 * "Split, Croatia", or whichever part is known. The provider sends an empty name for remote coordinates
 * (e.g. at sea) and may omit the country; with neither, a generic label keeps the heading meaningful.
 */
@Composable
private fun placeLabel(weather: CurrentWeather): String {
    val name = weather.locationName.takeIf(String::isNotBlank)
    val country = weather.countryCode?.let(::countryName)
    return when {
        name != null && country != null -> stringResource(R.string.home_place_with_country, name, country)
        name != null -> name
        country != null -> country
        else -> stringResource(R.string.home_place_unknown)
    }
}

/** Localized country name; falls back to the raw code when it isn't a valid region. */
private fun countryName(countryCode: String): String = try {
    Locale.Builder().setRegion(countryCode).build().displayCountry.ifBlank { countryCode }
} catch (
    @Suppress("SwallowedException") e: IllformedLocaleException,
) {
    countryCode
}
