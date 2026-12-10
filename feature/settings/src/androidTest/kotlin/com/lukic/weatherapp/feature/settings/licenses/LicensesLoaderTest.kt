package com.lukic.weatherapp.feature.settings.licenses

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lukic.weatherapp.feature.settings.test.R
import kotlin.coroutines.CoroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LicensesLoaderTest {

    // The test APK's own resources, where the sample file lives.
    private val context = InstrumentationRegistry.getInstrumentation().context
    private val dispatcher = CountingDispatcher()

    @Test
    fun load_readsTheLibrariesOnTheGivenDispatcher() = runTest {
        val loader = LicensesLoader(context, R.raw.test_licenses, dispatcher)

        val libraries = loader.load()

        assertEquals(listOf("Activity", "ktor-client-core"), libraries.map { it.name })
        assertTrue("Nothing ran on the given dispatcher", dispatcher.dispatches > 0)
    }

    @Test
    fun load_withoutTheFile_findsNoLibraries() = runTest {
        val loader = LicensesLoader(context, MISSING_RESOURCE, dispatcher)

        assertEquals(emptyList<OpenSourceLibrary>(), loader.load())
    }

    /** Runs its work right away, counting it, so a test can tell the work went through it. */
    private class CountingDispatcher : CoroutineDispatcher() {
        var dispatches = 0
            private set

        override fun dispatch(context: CoroutineContext, block: Runnable) {
            dispatches++
            block.run()
        }
    }

    private companion object {
        const val MISSING_RESOURCE = 0
    }
}
