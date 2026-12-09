package com.lukic.weatherapp.feature.settings.licenses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lukic.weatherapp.core.designsystem.icon.WeatherIcons
import com.lukic.weatherapp.core.designsystem.theme.WeatherTheme
import com.lukic.weatherapp.feature.settings.R
import com.lukic.weatherapp.feature.settings.openUriIfPossible

@Composable
internal fun LicensesRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LicensesViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LicensesScreen(uiState = uiState, onBack = onBack, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class) // TopAppBar
@Composable
internal fun LicensesScreen(uiState: LicensesUiState, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_licenses)) },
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
        // The list is read from the app's resources within milliseconds, so nothing is shown while loading.
        if (uiState is LicensesUiState.Success) {
            LibraryList(libraries = uiState.libraries, contentPadding = innerPadding)
        }
    }
}

@Composable
private fun LibraryList(libraries: List<OpenSourceLibrary>, contentPadding: PaddingValues) {
    // The id of the library whose license is shown; survives configuration changes.
    var openLibraryId by rememberSaveable { mutableStateOf<String?>(null) }
    // Read once for the list, not in every row.
    val separator = stringResource(R.string.licenses_separator)
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            // Centered and width-limited, so rows stay readable on large screens.
            .wrapContentWidth()
            .widthIn(max = WeatherTheme.dimensions.maxContentWidth),
        contentPadding = contentPadding,
    ) {
        items(libraries, key = { it.id }, contentType = { LIBRARY_ROW }) { library ->
            LibraryRow(library = library, separator = separator, onClick = { openLibraryId = library.id })
        }
    }
    libraries.firstOrNull { it.id == openLibraryId }?.let { library ->
        LicenseDialog(library = library, onDismiss = { openLibraryId = null })
    }
}

@Composable
private fun LibraryRow(library: OpenSourceLibrary, separator: String, onClick: () -> Unit) {
    val licenses = library.licenses.joinToString { it.name }
    val details = listOfNotNull(library.version, licenses.ifEmpty { null }).joinToString(separator)
    ListItem(
        onClick = onClick,
        supportingContent = details.ifEmpty { null }?.let { { Text(it) } },
    ) {
        Text(library.name)
    }
}

/** The [library]'s license texts; links to a license without text, and to the library's website. */
@Composable
private fun LicenseDialog(library: OpenSourceLibrary, onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    val website = library.website
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(library.name) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(WeatherTheme.dimensions.spacing.medium),
            ) {
                library.licenses.forEach { license -> LicenseText(license, onOpen = uriHandler::openUriIfPossible) }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.licenses_close)) }
        },
        dismissButton = website?.let {
            {
                TextButton(onClick = { uriHandler.openUriIfPossible(it) }) {
                    Text(stringResource(R.string.licenses_website))
                }
            }
        },
    )
}

@Composable
private fun LicenseText(license: OpenSourceLicense, onOpen: (String) -> Unit) {
    val text = license.text
    val url = license.url
    Column(verticalArrangement = Arrangement.spacedBy(WeatherTheme.dimensions.spacing.small)) {
        Text(
            text = license.name,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.semantics { heading() },
        )
        when {
            text != null -> Text(text = text, style = MaterialTheme.typography.bodySmall)

            url != null -> TextButton(onClick = { onOpen(url) }) {
                Text(stringResource(R.string.licenses_view_license))
            }
        }
    }
}

private const val LIBRARY_ROW = "library"
