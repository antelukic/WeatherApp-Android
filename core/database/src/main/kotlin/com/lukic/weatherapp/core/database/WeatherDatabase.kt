package com.lukic.weatherapp.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.lukic.weatherapp.core.database.dao.CurrentWeatherDao
import com.lukic.weatherapp.core.database.dao.ForecastDao
import com.lukic.weatherapp.core.database.dao.RecentCityDao
import com.lukic.weatherapp.core.database.entity.CurrentWeatherEntity
import com.lukic.weatherapp.core.database.entity.ForecastEntryEntity
import com.lukic.weatherapp.core.database.entity.RecentCityEntity

/**
 * Every schema change raises [version] and comes with a migration (an `AutoMigration` here, or a `Migration`
 * added to the builder in `DatabaseModule`), tested against the schema exported to `core/database/schemas`.
 * There is no destructive fallback: a missing migration fails instead of silently wiping the stored data.
 */
@Database(
    entities = [CurrentWeatherEntity::class, ForecastEntryEntity::class, RecentCityEntity::class],
    version = 2,
    exportSchema = true,
    autoMigrations = [
        // 2: current_weather.language.
        AutoMigration(from = 1, to = 2),
    ],
)
internal abstract class WeatherDatabase : RoomDatabase() {
    abstract fun currentWeatherDao(): CurrentWeatherDao

    abstract fun forecastDao(): ForecastDao

    abstract fun recentCityDao(): RecentCityDao

    companion object {
        const val NAME = "weather.db"
    }
}
