package com.lukic.weatherapp.core.datastore

import android.util.Log
import androidx.datastore.core.DataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

/**
 * [DataStore.data] that reads as [default] when the file can't be read (e.g. a storage error), instead of
 * failing every screen that observes it. Unreadable content is handled by the DataStore's corruption handler.
 */
internal fun <T> DataStore<T>.dataOrDefault(default: T): Flow<T> = data.catch { e ->
    if (e !is IOException) throw e
    Log.w(LOG_TAG, "Can't read stored data, using the defaults", e)
    emit(default)
}

/**
 * [DataStore.updateData] that leaves the stored data as it is when the file can't be written (e.g. full
 * storage). Observers keep showing the stored data, so the change visibly doesn't apply.
 */
internal suspend fun <T> DataStore<T>.updateDataOrKeep(transform: suspend (T) -> T) {
    try {
        updateData(transform)
    } catch (e: IOException) {
        Log.w(LOG_TAG, "Can't write stored data, keeping it as it was", e)
    }
}

private const val LOG_TAG = "DataStore"
