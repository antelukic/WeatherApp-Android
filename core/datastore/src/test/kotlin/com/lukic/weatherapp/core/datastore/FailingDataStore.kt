package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.DataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/** A DataStore whose file can't be read or written, like on failing storage. */
internal class FailingDataStore<T> : DataStore<T> {
    override val data: Flow<T> = flow { throw IOException("Storage failed") }

    override suspend fun updateData(transform: suspend (t: T) -> T): T = throw IOException("Storage failed")
}
