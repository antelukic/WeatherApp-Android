import java.io.StringReader
import java.util.Properties

plugins {
    alias(libs.plugins.weatherapp.android.library)
    alias(libs.plugins.weatherapp.hilt)
    alias(libs.plugins.kotlin.serialization)
}

/**
 * The OpenWeatherMap key is read from local.properties (WEATHER_API_KEY=...).
 * The build fails early when it is missing.
 */
val weatherApiKey: String = providers
    .fileContents(isolated.rootProject.projectDirectory.file("local.properties"))
    .asText
    .map { text -> Properties().apply { load(StringReader(text)) }.getProperty("WEATHER_API_KEY").orEmpty() }
    .orElse("")
    .get()
    .ifBlank {
        error("WEATHER_API_KEY is not set. Add `WEATHER_API_KEY=<your OpenWeatherMap key>` to local.properties.")
    }

android {
    namespace = "com.lukic.weatherapp.core.network"

    buildFeatures {
        buildConfig = true
    }

    defaultConfig {
        buildConfigField("String", "WEATHER_API_KEY", "\"$weatherApiKey\"")
    }
}

dependencies {
    api(projects.core.model)

    implementation(libs.kotlinx.serialization.json)
    implementation(libs.ktor.client.content.negotiation)
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.logging)
    implementation(libs.ktor.client.okhttp)
    implementation(libs.ktor.serialization.kotlinx.json)

    testImplementation(libs.ktor.client.mock)
}
