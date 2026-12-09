package com.lukic.weatherapp.core.datastore

import androidx.datastore.core.CorruptionException
import androidx.datastore.core.Serializer
import java.io.InputStream
import java.io.OutputStream
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Stores [SavedCitiesData] as JSON; unknown fields are ignored so older app versions can read newer files. */
internal object SavedCitiesSerializer : Serializer<SavedCitiesData> {
    private val json = Json { ignoreUnknownKeys = true }

    override val defaultValue = SavedCitiesData()

    override suspend fun readFrom(input: InputStream): SavedCitiesData = try {
        json.decodeFromString(SavedCitiesData.serializer(), input.readBytes().decodeToString())
    } catch (e: SerializationException) {
        throw CorruptionException("Saved cities can't be read", e)
    }

    override suspend fun writeTo(t: SavedCitiesData, output: OutputStream) {
        output.write(json.encodeToString(SavedCitiesData.serializer(), t).encodeToByteArray())
    }
}
