package com.lukic.weatherapp.feature.city

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.domain.repository.SavedCityRepository.Companion.MAX_SAVED_CITIES
import com.lukic.weatherapp.core.model.location.SavedCityStatus

/**
 * Bookmark toggle for saving a city. When the saved city limit is reached it is disabled, and its tooltip
 * (long press) and screen reader label explain why.
 */
@OptIn(ExperimentalMaterial3Api::class) // TooltipBox
@Composable
internal fun SaveCityButton(state: SavedCityStatus, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val label = when {
        state.isSaved -> stringResource(R.string.city_unsave)

        state.isLimitReached -> pluralStringResource(
            R.plurals.city_save_limit_reached,
            MAX_SAVED_CITIES,
            MAX_SAVED_CITIES,
        )

        else -> stringResource(R.string.city_save)
    }
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(TooltipAnchorPosition.Below),
        tooltip = { PlainTooltip { Text(label) } },
        state = rememberTooltipState(),
        modifier = modifier,
    ) {
        IconButton(onClick = onClick, enabled = !state.isLimitReached) {
            Icon(
                painter = painterResource(if (state.isSaved) WeatherIcons.Saved else WeatherIcons.Save),
                contentDescription = label,
            )
        }
    }
}
