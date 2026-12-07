package com.lukic.weatherapp.core.model.weather

/** UV index value with its WHO exposure category. */
@JvmInline
value class UvIndex(val value: Double) {
    val level: UvLevel
        get() = when {
            value < LOW_MAX -> UvLevel.Low
            value < MODERATE_MAX -> UvLevel.Moderate
            value < HIGH_MAX -> UvLevel.High
            value < VERY_HIGH_MAX -> UvLevel.VeryHigh
            else -> UvLevel.Extreme
        }

    private companion object {
        const val LOW_MAX = 3.0
        const val MODERATE_MAX = 6.0
        const val HIGH_MAX = 8.0
        const val VERY_HIGH_MAX = 11.0
    }
}

enum class UvLevel { Low, Moderate, High, VeryHigh, Extreme }
