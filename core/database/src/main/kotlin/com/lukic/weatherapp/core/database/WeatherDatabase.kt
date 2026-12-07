package com.lukic.weatherapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lukic.weatherapp.core.database.dao.CurrentWeatherDao
import com.lukic.weatherapp.core.database.entity.CurrentWeatherEntity

@Database(
    entities = [CurrentWeatherEntity::class],
    version = 1,
    exportSchema = true,
)
internal abstract class WeatherDatabase : RoomDatabase() {
    abstract fun currentWeatherDao(): CurrentWeatherDao

    companion object {
        const val NAME = "weather.db"
    }
}
