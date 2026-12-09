plugins {
    alias(libs.plugins.weatherapp.jvm.library)
}

// Test helpers shared by the modules' unit tests.
dependencies {
    api(libs.junit4)
    api(libs.kotlinx.coroutines.test)
    api(projects.core.domain)
}
