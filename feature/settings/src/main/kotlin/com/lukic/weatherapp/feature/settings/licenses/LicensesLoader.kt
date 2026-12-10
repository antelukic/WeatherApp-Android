package com.lukic.weatherapp.feature.settings.licenses

import android.content.Context
import android.content.res.Resources
import android.util.Log
import androidx.annotation.RawRes
import com.lukic.weatherapp.core.common.Dispatcher
import com.lukic.weatherapp.core.common.WeatherDispatchers
import com.lukic.weatherapp.feature.settings.di.LicensesResource
import com.mikepenz.aboutlibraries.Libs
import com.mikepenz.aboutlibraries.entity.Library
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Reads the open-source libraries the build generated (see [LicensesResource]). */
class LicensesLoader @Inject constructor(
    @param:ApplicationContext private val context: Context,
    @param:LicensesResource @param:RawRes private val licensesResource: Int,
    @param:Dispatcher(WeatherDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
) {
    /**
     * The libraries sorted by name; parsing ~130 entries is too slow for the main thread. An unreadable file
     * (only a broken build) reads as no libraries rather than crashing the screen.
     */
    suspend fun load(): List<OpenSourceLibrary> = withContext(ioDispatcher) {
        try {
            val json = context.resources.openRawResource(licensesResource).bufferedReader().use { it.readText() }
            parseLibraries(json)
        } catch (e: IOException) {
            Log.e(LOG_TAG, "Can't read the open-source licenses", e)
            emptyList()
        } catch (e: Resources.NotFoundException) {
            Log.e(LOG_TAG, "The open-source licenses are missing from the build", e)
            emptyList()
        }
    }

    private companion object {
        const val LOG_TAG = "Licenses"
    }
}

/** The libraries in AboutLibraries' [json], sorted by name. */
internal fun parseLibraries(json: String): List<OpenSourceLibrary> = Libs.Builder().withJson(json).build().libraries
    .map { it.asOpenSourceLibrary() }
    .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })

private fun Library.asOpenSourceLibrary() = OpenSourceLibrary(
    id = uniqueId,
    name = name,
    version = artifactVersion?.takeIf { it.isNotBlank() },
    website = website?.takeIf { it.isNotBlank() },
    licenses = licenses.map { license ->
        OpenSourceLicense(
            name = license.name,
            text = license.licenseContent?.takeIf { it.isNotBlank() },
            url = license.url?.takeIf { it.isNotBlank() },
        )
    },
)
