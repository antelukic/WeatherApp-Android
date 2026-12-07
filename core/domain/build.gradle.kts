plugins {
    alias(libs.plugins.weatherapp.jvm.library)
    alias(libs.plugins.weatherapp.hilt)
}

dependencies {
    api(projects.core.model)

    api(libs.kotlinx.coroutines.core)

    testImplementation(libs.mockk)
}
