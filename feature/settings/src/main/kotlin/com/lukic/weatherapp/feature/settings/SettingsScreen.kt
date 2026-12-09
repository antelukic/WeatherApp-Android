package com.lukic.weatherapp.feature.settings

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.units.UnitSettings

@Composable
internal fun SettingsRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SettingsScreen(uiState = uiState, onBack = onBack, onAction = viewModel::onAction, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class) // TopAppBar
@Composable
internal fun SettingsScreen(
    uiState: SettingsUiState,
    onBack: () -> Unit,
    onAction: (SettingsAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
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
    ) { innerPadding ->
        // The stored settings are read within milliseconds, so nothing is shown while loading.
        if (uiState is SettingsUiState.Success) {
            SettingsContent(units = uiState.units, onAction = onAction, contentPadding = innerPadding)
        }
    }
}

/**
 * One unit setting: a row showing the current choice and the dialog to change it. [choose] makes the action
 * for a picked unit, `null` going back to the device's.
 */
private class UnitSetting<T : Any>(
    @param:StringRes val title: Int,
    val units: List<T>,
    val chosen: T?,
    val device: T,
    val label: @Composable (T) -> String,
    val choose: (T?) -> SettingsAction,
) {
    /** The chosen unit, or the device's when none is chosen. */
    @Composable
    fun summary(): String = if (chosen != null) label(chosen) else deviceLabel()

    @Composable
    fun deviceLabel(): String = stringResource(R.string.settings_unit_device, label(device))
}

private fun UnitSettings.asUnitSettingList(): List<UnitSetting<*>> = listOf(
    UnitSetting(
        title = R.string.settings_temperature,
        units = TemperatureUnit.entries,
        chosen = chosen.temperature,
        device = device.temperature,
        label = { it.label() },
        choose = SettingsAction::ChooseTemperatureUnit,
    ),
    UnitSetting(
        title = R.string.settings_wind_speed,
        units = SpeedUnit.entries,
        chosen = chosen.speed,
        device = device.speed,
        label = { it.label() },
        choose = SettingsAction::ChooseSpeedUnit,
    ),
    UnitSetting(
        title = R.string.settings_distance,
        units = DistanceUnit.entries,
        chosen = chosen.distance,
        device = device.distance,
        label = { it.label() },
        choose = SettingsAction::ChooseDistanceUnit,
    ),
    UnitSetting(
        title = R.string.settings_pressure,
        units = PressureUnit.entries,
        chosen = chosen.pressure,
        device = device.pressure,
        label = { it.label() },
        choose = SettingsAction::ChoosePressureUnit,
    ),
)

@Composable
private fun SettingsContent(units: UnitSettings, onAction: (SettingsAction) -> Unit, contentPadding: PaddingValues) {
    val settings = units.asUnitSettingList()
    // The title of the setting whose dialog is open; a string resource id survives configuration changes.
    var openDialog by rememberSaveable { mutableStateOf<Int?>(null) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            // Centered and width-limited, so rows stay readable on large screens.
            .wrapContentWidth()
            .widthIn(max = WeatherTheme.dimensions.maxContentWidth),
    ) {
        SectionHeader(stringResource(R.string.settings_units))
        settings.forEach { setting ->
            ListItem(onClick = { openDialog = setting.title }, supportingContent = { Text(setting.summary()) }) {
                Text(stringResource(setting.title))
            }
        }
    }

    settings.firstOrNull { it.title == openDialog }?.let { setting ->
        UnitChoiceDialog(setting = setting, onAction = onAction, onDismiss = { openDialog = null })
    }
}

@Composable
private fun SectionHeader(text: String) {
    val spacing = WeatherTheme.dimensions.spacing
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(horizontal = spacing.large)
            .padding(top = spacing.large, bottom = spacing.small)
            .semantics { heading() },
    )
}

/**
 * Lets the user pick one of the [setting]'s units, or go back to the device's. Picking closes the dialog, as in
 * the system settings.
 */
@Composable
private fun <T : Any> UnitChoiceDialog(
    setting: UnitSetting<T>,
    onAction: (SettingsAction) -> Unit,
    onDismiss: () -> Unit,
) {
    val choose = { unit: T? ->
        onAction(setting.choose(unit))
        onDismiss()
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(setting.title)) },
        text = {
            Column(modifier = Modifier.selectableGroup()) {
                ChoiceRow(text = setting.deviceLabel(), selected = setting.chosen == null, onClick = { choose(null) })
                setting.units.forEach { unit ->
                    ChoiceRow(text = setting.label(unit), selected = setting.chosen == unit, onClick = { choose(unit) })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.settings_cancel)) }
        },
    )
}

@Composable
private fun ChoiceRow(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(WeatherTheme.dimensions.spacing.large),
    ) {
        // The row is the selectable element; the radio button only shows the state.
        RadioButton(selected = selected, onClick = null)
        Text(text = text, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun TemperatureUnit.label(): String = stringResource(
    when (this) {
        TemperatureUnit.Celsius -> R.string.settings_unit_celsius
        TemperatureUnit.Fahrenheit -> R.string.settings_unit_fahrenheit
    },
)

@Composable
private fun SpeedUnit.label(): String = stringResource(
    when (this) {
        SpeedUnit.KilometersPerHour -> R.string.settings_unit_kilometers_per_hour
        SpeedUnit.MilesPerHour -> R.string.settings_unit_miles_per_hour
        SpeedUnit.MetersPerSecond -> R.string.settings_unit_meters_per_second
        SpeedUnit.Knots -> R.string.settings_unit_knots
    },
)

@Composable
private fun DistanceUnit.label(): String = stringResource(
    when (this) {
        DistanceUnit.Kilometers -> R.string.settings_unit_kilometers
        DistanceUnit.Miles -> R.string.settings_unit_miles
    },
)

@Composable
private fun PressureUnit.label(): String = stringResource(
    when (this) {
        PressureUnit.Hectopascals -> R.string.settings_unit_hectopascals
        PressureUnit.InchesOfMercury -> R.string.settings_unit_inches_of_mercury
        PressureUnit.MillimetersOfMercury -> R.string.settings_unit_millimeters_of_mercury
    },
)
