package com.lukic.weatherapp.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.lukic.weatherapp.core.database.entity.RecentCityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecentCityDao {
    /** The recently picked cities, newest first. */
    @Query("SELECT * FROM recent_city ORDER BY pickedAtEpochMillis DESC")
    fun observe(): Flow<List<RecentCityEntity>>

    /** Stores [city] (or moves it to the top when already stored) and keeps only the newest [keep] cities. */
    @Transaction
    suspend fun add(city: RecentCityEntity, keep: Int) {
        upsert(city)
        deleteAllButNewest(keep)
    }

    @Query("DELETE FROM recent_city WHERE locationKey = :locationKey")
    suspend fun delete(locationKey: String)

    @Query("DELETE FROM recent_city")
    suspend fun deleteAll()

    @Upsert
    suspend fun upsert(city: RecentCityEntity)

    @Query(
        """
        DELETE FROM recent_city WHERE locationKey NOT IN
            (SELECT locationKey FROM recent_city ORDER BY pickedAtEpochMillis DESC LIMIT :keep)
        """,
    )
    suspend fun deleteAllButNewest(keep: Int)
}
