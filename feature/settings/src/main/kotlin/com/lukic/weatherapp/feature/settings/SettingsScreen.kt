package com.lukic.weatherapp.feature.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.core.model.settings.NotificationType
import com.lukic.weatherapp.core.model.settings.ThemeMode
import com.lukic.weatherapp.core.model.settings.anyOn
import com.lukic.weatherapp.core.model.units.DistanceUnit
import com.lukic.weatherapp.core.model.units.PressureUnit
import com.lukic.weatherapp.core.model.units.SpeedUnit
import com.lukic.weatherapp.core.model.units.TemperatureUnit
import com.lukic.weatherapp.core.model.units.UnitSettings
import kotlin.enums.enumEntries

@Composable
internal fun SettingsRoute(
    onBack: () -> Unit,
    onSavedCitiesClick: () -> Unit,
    onLicensesClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var notificationAccess by remember { mutableStateOf(context.notificationAccess()) }
    // Re-check on every resume: the user may have changed a permission in the system settings.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { notificationAccess = context.notificationAccess() }
    // The user just refused notifications; reset once they're allowed.
    var notificationsDenied by rememberSaveable { mutableStateOf(false) }
    // The switch the user turned on while the permission is asked for; it's turned on once granted.
    var pendingNotification by rememberSaveable { mutableStateOf<NotificationType?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationAccess = context.notificationAccess()
        val type = pendingNotification
        pendingNotification = null
        when {
            !granted -> notificationsDenied = true
            type != null -> viewModel.onAction(SettingsAction.SetNotification(type, enabled = true))
        }
    }
    val anyNotificationOn = (uiState as? SettingsUiState.Success)?.notifications
        ?.anyOn == true

    SettingsScreen(
        uiState = uiState,
        notificationAccess = notificationAccess,
        // Shown once the user wants a notification that the system blocks, until it's allowed.
        showNotificationsBlocked =
            !notificationAccess.notificationsEnabled && (notificationsDenied || anyNotificationOn),
        onBack = onBack,
        onSavedCitiesClick = onSavedCitiesClick,
        onLicensesClick = onLicensesClick,
        onNotificationChange = { type, enabled ->
            when {
                !enabled || notificationAccess.notificationsEnabled ->
                    viewModel.onAction(SettingsAction.SetNotification(type, enabled))

                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> {
                    pendingNotification = type
                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }

                // Before Android 13 there's no permission to ask for: the user blocked them in the system settings.
                else -> notificationsDenied = true
            }
        },
        onOpenNotificationSettings = { type ->
            context.startActivityIfPossible(context.notificationSettingsIntent(type))
        },
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class) // TopAppBar
@Composable
internal fun SettingsScreen(
    uiState: SettingsUiState,
    notificationAccess: NotificationAccess,
    showNotificationsBlocked: Boolean,
    onBack: () -> Unit,
    onSavedCitiesClick: () -> Unit,
    onLicensesClick: () -> Unit,
    onNotificationChange: (NotificationType, Boolean) -> Unit,
    onOpenNotificationSettings: (NotificationType?) -> Unit,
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
            SettingsContent(
                uiState = uiState,
                notificationAccess = notificationAccess,
                showNotificationsBlocked = showNotificationsBlocked,
                onSavedCitiesClick = onSavedCitiesClick,
                onLicensesClick = onLicensesClick,
                onNotificationChange = onNotificationChange,
                onOpenNotificationSettings = onOpenNotificationSettings,
                onAction = onAction,
                contentPadding = innerPadding,
            )
        }
    }
}

/**
 * One setting picked from a few [options]: a row showing the [selected] option and a dialog to change it.
 * [choose] makes the action for a picked option.
 */
private class ChoiceSetting<T>(
    @param:StringRes val title: Int,
    @param:DrawableRes val icon: Int,
    val options: List<T>,
    val selected: T,
    val label: @Composable (T) -> String,
    val choose: (T) -> SettingsAction,
)

/** A unit setting: every unit of [T] plus `null` for "Use device settings", which shows the [device] unit. */
@Suppress("LongParameterList") // What the row shows, and how its options are named and picked.
private inline fun <reified T : Enum<T>> unitSetting(
    @StringRes title: Int,
    @DrawableRes icon: Int,
    chosen: T?,
    device: T,
    noinline label: @Composable (T) -> String,
    noinline choose: (T?) -> SettingsAction,
) = ChoiceSetting(
    title = title,
    icon = icon,
    options = listOf(null) + enumEntries<T>(),
    selected = chosen,
    label = { unit -> if (unit != null) label(unit) else stringResource(R.string.settings_unit_device, label(device)) },
    choose = choose,
)

private fun themeSetting(themeMode: ThemeMode) = ChoiceSetting(
    title = R.string.settings_theme,
    icon = WeatherIcons.Theme,
    options = ThemeMode.entries,
    selected = themeMode,
    label = { it.label() },
    choose = SettingsAction::ChooseThemeMode,
)

private fun UnitSettings.asSettingList(): List<ChoiceSetting<*>> = listOf(
    unitSetting(
        title = R.string.settings_temperature,
        icon = WeatherIcons.Temperature,
        chosen = chosen.temperature,
        device = device.temperature,
        label = { it.label() },
        choose = SettingsAction::ChooseTemperatureUnit,
    ),
    unitSetting(
        title = R.string.settings_wind_speed,
        icon = WeatherIcons.Wind,
        chosen = chosen.speed,
        device = device.speed,
        label = { it.label() },
        choose = SettingsAction::ChooseSpeedUnit,
    ),
    unitSetting(
        title = R.string.settings_distance,
        icon = WeatherIcons.Distance,
        chosen = chosen.distance,
        device = device.distance,
        label = { it.label() },
        choose = SettingsAction::ChooseDistanceUnit,
    ),
    unitSetting(
        title = R.string.settings_pressure,
        icon = WeatherIcons.Pressure,
        chosen = chosen.pressure,
        device = device.pressure,
        label = { it.label() },
        choose = SettingsAction::ChoosePressureUnit,
    ),
)

@Composable
private fun SettingsContent(
    uiState: SettingsUiState.Success,
    notificationAccess: NotificationAccess,
    showNotificationsBlocked: Boolean,
    onSavedCitiesClick: () -> Unit,
    onLicensesClick: () -> Unit,
    onNotificationChange: (NotificationType, Boolean) -> Unit,
    onOpenNotificationSettings: (NotificationType?) -> Unit,
    onAction: (SettingsAction) -> Unit,
    contentPadding: PaddingValues,
) {
    val appearance = listOf(themeSetting(uiState.themeMode))
    val units = uiState.units.asSettingList()
    // The title of the setting whose dialog is open; a string resource id survives configuration changes.
    var openDialog by rememberSaveable { mutableStateOf<Int?>(null) }
    var timeDialogOpen by rememberSaveable { mutableStateOf(false) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(contentPadding)
            // Centered and width-limited, so rows stay readable on large screens.
            .wrapContentWidth()
            .widthIn(max = WeatherTheme.dimensions.maxContentWidth)
            .padding(bottom = WeatherTheme.dimensions.spacing.extraLarge),
    ) {
        SectionHeader(stringResource(R.string.settings_locations))
        SettingsCard(
            rows = listOf {
                SavedCitiesRow(
                    count = uiState.savedCityCount,
                    max = uiState.maxSavedCities,
                    onClick = onSavedCitiesClick,
                )
            },
        )
        NotificationsSection(
            settings = uiState.notifications,
            access = notificationAccess,
            showBlocked = showNotificationsBlocked,
            onNotificationChange = onNotificationChange,
            onTimeClick = { timeDialogOpen = true },
            onOpenNotificationSettings = onOpenNotificationSettings,
        )
        SettingsSection(title = R.string.settings_appearance, settings = appearance, onClick = { openDialog = it })
        SettingsSection(title = R.string.settings_units, settings = units, onClick = { openDialog = it })
        AboutSection(appVersion = uiState.appVersion, onLicensesClick = onLicensesClick)
    }

    (appearance + units).firstOrNull { it.title == openDialog }?.let { setting ->
        ChoiceDialog(setting = setting, onAction = onAction, onDismiss = { openDialog = null })
    }
    if (timeDialogOpen) {
        MorningSummaryTimeDialog(
            time = uiState.notifications.morningSummaryTime,
            onConfirm = { time ->
                onAction(SettingsAction.SetMorningSummaryTime(time))
                timeDialogOpen = false
            },
            onDismiss = { timeDialogOpen = false },
        )
    }
}

/** A titled group of settings; [onClick] gets the title of the tapped setting. */
@Composable
private fun SettingsSection(@StringRes title: Int, settings: List<ChoiceSetting<*>>, onClick: (Int) -> Unit) {
    SectionHeader(stringResource(title))
    SettingsCard(
        rows = settings.map { setting -> { SettingRow(setting = setting, onClick = { onClick(setting.title) }) } },
    )
}

/** Opens the saved cities screen; shows how many are saved out of the limit. */
@Composable
private fun SavedCitiesRow(count: Int, max: Int, onClick: () -> Unit) {
    val summary = when (count) {
        0 -> stringResource(R.string.settings_saved_cities_none)
        else -> pluralStringResource(R.plurals.settings_saved_cities_count, max, count, max)
    }
    SettingsNavigationRow(
        icon = WeatherIcons.SavedPlaces,
        title = stringResource(R.string.settings_saved_cities),
        summary = summary,
        onClick = onClick,
    )
}

/** A row that opens another screen or a dialog, ending in a chevron; [summary] shows its current value, if any. */
@Composable
internal fun SettingsNavigationRow(
    @DrawableRes icon: Int,
    title: String,
    onClick: () -> Unit,
    summary: String? = null,
    enabled: Boolean = true,
) {
    ListItem(
        onClick = onClick,
        enabled = enabled,
        leadingContent = { SettingsRowIcon(icon) },
        trailingContent = { Icon(painterResource(WeatherIcons.ChevronForward), contentDescription = null) },
        supportingContent = summary?.let { { Text(it) } },
        verticalAlignment = Alignment.CenterVertically,
        colors = settingsRowColors(),
    ) {
        Text(title)
    }
}

/** The app's version, credits for the data it shows (linking to the providers, as they ask) and licenses. */
@Composable
private fun AboutSection(appVersion: String, onLicensesClick: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    SectionHeader(stringResource(R.string.settings_about))
    SettingsCard(
        rows = listOf(
            {
                ListItem(
                    leadingContent = { SettingsRowIcon(WeatherIcons.Info) },
                    supportingContent = { Text(appVersion) },
                    verticalAlignment = Alignment.CenterVertically,
                    colors = settingsRowColors(),
                ) {
                    Text(stringResource(R.string.settings_version))
                }
            },
            {
                WebsiteRow(
                    icon = WeatherIcons.PartlyCloudyDay,
                    title = stringResource(R.string.settings_weather_data),
                    source = stringResource(R.string.settings_weather_data_source),
                    onClick = { uriHandler.openUriIfPossible(OPEN_WEATHER_MAP_URL) },
                )
            },
            {
                WebsiteRow(
                    icon = WeatherIcons.UvIndex,
                    title = stringResource(R.string.settings_uv_index),
                    source = stringResource(R.string.settings_uv_index_source),
                    onClick = { uriHandler.openUriIfPossible(CURRENT_UV_INDEX_URL) },
                )
            },
            {
                SettingsNavigationRow(
                    icon = WeatherIcons.Licenses,
                    title = stringResource(R.string.settings_licenses),
                    onClick = onLicensesClick,
                )
            },
        ),
    )
}

/** A credit that opens the [source]'s website; screen readers announce that it does. */
@Composable
private fun WebsiteRow(@DrawableRes icon: Int, title: String, source: String, onClick: () -> Unit) {
    ListItem(
        leadingContent = { SettingsRowIcon(icon) },
        trailingContent = { Icon(painterResource(WeatherIcons.OpenInBrowser), contentDescription = null) },
        supportingContent = { Text(source) },
        verticalAlignment = Alignment.CenterVertically,
        colors = settingsRowColors(),
        modifier = Modifier.clickable(
            onClickLabel = stringResource(R.string.settings_open_website),
            role = Role.Button,
            onClick = onClick,
        ),
    ) {
        Text(title)
    }
}

@Composable
private fun <T> SettingRow(setting: ChoiceSetting<T>, onClick: () -> Unit) {
    SettingsNavigationRow(
        icon = setting.icon,
        title = stringResource(setting.title),
        summary = setting.label(setting.selected),
        onClick = onClick,
    )
}

/** Lets the user pick one of the [setting]'s options. Picking closes the dialog, as in the system settings. */
@Composable
private fun <T> ChoiceDialog(setting: ChoiceSetting<T>, onAction: (SettingsAction) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(setting.title)) },
        text = {
            Column(modifier = Modifier.selectableGroup()) {
                setting.options.forEach { option ->
                    ChoiceRow(
                        text = setting.label(option),
                        selected = option == setting.selected,
                        onClick = {
                            onAction(setting.choose(option))
                            onDismiss()
                        },
                    )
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

@Composable
private fun ThemeMode.label(): String = stringResource(
    when (this) {
        ThemeMode.System -> R.string.settings_theme_system
        ThemeMode.Light -> R.string.settings_theme_light
        ThemeMode.Dark -> R.string.settings_theme_dark
    },
)

private const val OPEN_WEATHER_MAP_URL = "https://openweathermap.org"
private const val CURRENT_UV_INDEX_URL = "https://currentuvindex.com"
