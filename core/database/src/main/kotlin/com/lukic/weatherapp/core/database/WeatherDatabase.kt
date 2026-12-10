package com.lukic.weatherapp.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.lukic.weatherapp.core.database.dao.CurrentWeatherDao
import com.lukic.weatherapp.core.database.dao.ForecastDao
import com.lukic.weatherapp.core.database.dao.RecentCityDao
import com.lukic.weatherapp.core.database.entity.CurrentWeatherEntity
import com.lukic.weatherapp.core.database.entity.ForecastEntryEntity
import com.lukic.weatherapp.core.database.entity.RecentCityEntity

@Database(
    entities = [CurrentWeatherEntity::class, ForecastEntryEntity::class, RecentCityEntity::class],
    version = 5,
    exportSchema = true,
)
internal abstract class WeatherDatabase : RoomDatabase() {
    abstract fun currentWeatherDao(): CurrentWeatherDao

    abstract fun forecastDao(): ForecastDao

    abstract fun recentCityDao(): RecentCityDao

    companion object {
        const val NAME = "weather.db"
    }
}
