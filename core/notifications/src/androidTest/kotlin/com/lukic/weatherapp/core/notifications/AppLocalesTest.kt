package com.lukic.weatherapp.core.notifications

import android.app.Application
import android.content.res.Configuration
import android.os.LocaleList
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppLocalesTest {

    @Test
    fun emitsTheCurrentLanguageAndThenEachChange() = runBlocking {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val current = application.resources.configuration
        val other = if (current.locales[0].language == "de") "fr" else "de"
        val languages = Channel<String?>(Channel.UNLIMITED)
        val collecting = launch(Dispatchers.Default) {
            application.appLocales().collect { languages.send(it[0]?.language) }
        }

        // The first value comes once it's listening.
        assertEquals(current.locales[0].language, withTimeout(TIMEOUT_MS) { languages.receive() })
        // What Android does when the phone's or the app's language changes, without changing the device.
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            application.onConfigurationChanged(
                Configuration(current).apply { setLocales(LocaleList.forLanguageTags(other)) },
            )
        }
        assertEquals(other, withTimeout(TIMEOUT_MS) { languages.receive() })

        collecting.cancel()
    }

    private companion object {
        const val TIMEOUT_MS = 5_000L
    }
}
