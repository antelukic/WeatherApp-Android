package com.lukic.weatherapp.feature.settings.licenses

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** On a device: the AboutLibraries parser uses Android's JSON classes. */
@RunWith(AndroidJUnit4::class)
class ParseLibrariesTest {

    @Test
    fun librariesAreSortedByName_andKeepTheirVersionWebsiteAndLicenseTexts() {
        val json = """
            {
              "libraries": [
                { "uniqueId": "io.ktor:ktor-client-core", "name": "ktor-client-core", "artifactVersion": "3.6.2",
                  "website": "https://ktor.io", "licenses": ["Apache-2.0"] },
                { "uniqueId": "androidx.activity:activity", "name": "Activity", "artifactVersion": "1.13.0",
                  "licenses": ["Apache-2.0"] },
                { "uniqueId": "com.google.material:material-symbols", "name": "Material Symbols", "website": "",
                  "licenses": ["Apache-2.0"] },
                { "uniqueId": "com.google.android.gms:play-services-base", "name": "play-services-base",
                  "artifactVersion": "18.7.0", "licenses": ["ASDKL"] }
              ],
              "licenses": {
                "Apache-2.0": { "name": "Apache License 2.0", "content": "Apache text", "hash": "Apache-2.0",
                  "url": "https://spdx.org/licenses/Apache-2.0.html", "spdxId": "Apache-2.0" },
                "ASDKL": { "name": "Android Software Development Kit License", "content": "", "hash": "ASDKL",
                  "url": "https://developer.android.com/studio/terms.html" }
              }
            }
        """.trimIndent()
        val apache = OpenSourceLicense("Apache License 2.0", "Apache text", "https://spdx.org/licenses/Apache-2.0.html")

        assertEquals(
            listOf(
                OpenSourceLibrary("androidx.activity:activity", "Activity", "1.13.0", null, listOf(apache)),
                OpenSourceLibrary(
                    "io.ktor:ktor-client-core",
                    "ktor-client-core",
                    "3.6.2",
                    "https://ktor.io",
                    listOf(apache),
                ),
                OpenSourceLibrary(
                    "com.google.material:material-symbols",
                    "Material Symbols",
                    null,
                    null,
                    listOf(apache),
                ),
                OpenSourceLibrary(
                    "com.google.android.gms:play-services-base",
                    "play-services-base",
                    "18.7.0",
                    null,
                    listOf(
                        OpenSourceLicense(
                            "Android Software Development Kit License",
                            text = null,
                            url = "https://developer.android.com/studio/terms.html",
                        ),
                    ),
                ),
            ),
            parseLibraries(json),
        )
    }
}
