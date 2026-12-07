plugins {
    alias(libs.plugins.weatherapp.android.library)
    alias(libs.plugins.weatherapp.android.room)
    alias(libs.plugins.weatherapp.hilt)
}

android {
    namespace = "com.lukic.weatherapp.core.database"
}

dependencies {
    api(projects.core.model)

    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.turbine)
}
