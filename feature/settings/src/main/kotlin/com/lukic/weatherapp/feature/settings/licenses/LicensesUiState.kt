package com.lukic.weatherapp.feature.settings.licenses

sealed interface LicensesUiState {
    /** The license list isn't read yet. */
    data object Loading : LicensesUiState

    /** The app's open-source [libraries], sorted by name. */
    data class Success(val libraries: List<OpenSourceLibrary>) : LicensesUiState
}

/** A library the app uses, with its [licenses]; [version] and [website] are `null` when unknown. */
data class OpenSourceLibrary(
    val id: String,
    val name: String,
    val version: String?,
    val website: String?,
    val licenses: List<OpenSourceLicense>,
)

/** A license by [name]; [text] is `null` when the license data has no text, and [url] links to it instead. */
data class OpenSourceLicense(val name: String, val text: String?, val url: String?)
