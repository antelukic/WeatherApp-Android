package com.lukic.weatherapp.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.lukic.weatherapp.core.database.entity.CurrentWeatherEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CurrentWeatherDao {
    @Query("SELECT * FROM current_weather WHERE locationKey = :locationKey")
    fun observe(locationKey: String): Flow<CurrentWeatherEntity?>

    @Query("SELECT fetchedAtEpochMillis FROM current_weather WHERE locationKey = :locationKey")
    suspend fun getFetchedAt(locationKey: String): Long?

    /** The language the location's place name was fetched in. */
    @Query("SELECT language FROM current_weather WHERE locationKey = :locationKey")
    suspend fun getLanguage(locationKey: String): String?

    @Upsert
    suspend fun upsert(entity: CurrentWeatherEntity)

    /** Removes every location fetched before [epochMillis]. */
    @Query("DELETE FROM current_weather WHERE fetchedAtEpochMillis < :epochMillis")
    suspend fun deleteFetchedBefore(epochMillis: Long)
}
