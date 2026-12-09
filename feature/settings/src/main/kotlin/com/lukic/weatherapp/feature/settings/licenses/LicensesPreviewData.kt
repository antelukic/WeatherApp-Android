package com.lukic.weatherapp.feature.settings.licenses

internal object LicensesPreviewData {
    private val apache = OpenSourceLicense(
        name = "Apache License 2.0",
        text = "Licensed under the Apache License, Version 2.0 (the \"License\"); you may not use this file except " +
            "in compliance with the License.",
        url = "https://spdx.org/licenses/Apache-2.0.html",
    )

    val ktor = OpenSourceLibrary(
        id = "io.ktor:ktor-client-core",
        name = "ktor-client-core",
        version = "3.6.2",
        website = "https://ktor.io",
        licenses = listOf(apache),
    )
    val materialSymbols = OpenSourceLibrary(
        id = "com.google.material:material-symbols",
        name = "Material Symbols",
        version = null,
        website = "https://fonts.google.com/icons",
        licenses = listOf(apache),
    )
    val playServices = OpenSourceLibrary(
        id = "com.google.android.gms:play-services-location",
        name = "play-services-location",
        version = "21.4.0",
        website = null,
        licenses = listOf(
            OpenSourceLicense(
                name = "Android Software Development Kit License",
                text = null,
                url = "https://developer.android.com/studio/terms.html",
            ),
        ),
    )

    val success = LicensesUiState.Success(listOf(ktor, materialSymbols, playServices))
}
