package com.lukic.weatherapp.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.lukic.weatherapp.core.database.entity.ForecastEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ForecastDao {
    /** The cached forecast steps for [locationKey], oldest first; empty if nothing is cached. */
    @Query("SELECT * FROM forecast_entry WHERE locationKey = :locationKey ORDER BY timeEpochSeconds")
    fun observe(locationKey: String): Flow<List<ForecastEntryEntity>>

    @Query("SELECT MIN(fetchedAtEpochMillis) FROM forecast_entry WHERE locationKey = :locationKey")
    suspend fun getFetchedAt(locationKey: String): Long?

    /** Replaces the whole cached forecast of [locationKey] with [entries] in one transaction. */
    @Transaction
    suspend fun replace(locationKey: String, entries: List<ForecastEntryEntity>) {
        deleteLocation(locationKey)
        insert(entries)
    }

    /** Removes every location fetched before [epochMillis]. */
    @Query("DELETE FROM forecast_entry WHERE fetchedAtEpochMillis < :epochMillis")
    suspend fun deleteFetchedBefore(epochMillis: Long)

    @Query("DELETE FROM forecast_entry WHERE locationKey = :locationKey")
    suspend fun deleteLocation(locationKey: String)

    @Insert
    suspend fun insert(entries: List<ForecastEntryEntity>)
}
