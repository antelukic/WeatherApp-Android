plugins {
    alias(libs.plugins.weatherapp.android.library)
    alias(libs.plugins.weatherapp.hilt)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.lukic.weatherapp.core.datastore"
    // Storage errors are logged with android.util.Log, which local unit tests don't provide.
    testOptions.unitTests.isReturnDefaultValues = true
}

dependencies {
    api(projects.core.model)

    implementation(libs.androidx.dataStore)
    implementation(libs.kotlinx.serialization.json)
}
