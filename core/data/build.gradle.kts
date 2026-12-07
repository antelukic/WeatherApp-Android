plugins {
    alias(libs.plugins.weatherapp.android.library)
    alias(libs.plugins.weatherapp.hilt)
}

android {
    namespace = "com.lukic.weatherapp.core.data"
}

dependencies {
    api(projects.core.domain)

    implementation(projects.core.database)
    implementation(projects.core.datastore)
    implementation(projects.core.network)

    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.mockk)
}
