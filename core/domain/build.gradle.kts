plugins {
    alias(libs.plugins.weatherapp.jvm.library)
    alias(libs.plugins.weatherapp.hilt)
}

dependencies {
    api(projects.core.model)

    implementation(libs.kotlinx.coroutines.core)
}
