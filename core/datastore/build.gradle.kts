plugins {
    alias(libs.plugins.weatherapp.android.library)
    alias(libs.plugins.weatherapp.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.lukic.weatherapp.core.datastore"
}

dependencies {
    api(projects.core.model)

    implementation(libs.androidx.dataStore)
    implementation(libs.kotlinx.serialization.json)
}
