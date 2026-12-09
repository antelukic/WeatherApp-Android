plugins {
    alias(libs.plugins.weatherapp.android.feature)
    alias(libs.plugins.screenshot)
}

android {
    namespace = "com.lukic.weatherapp.feature.search"
    experimentalProperties["android.experimental.enableScreenshotTest"] = true
}

dependencies {
    implementation(projects.feature.city)

    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
    screenshotTestImplementation(libs.screenshot.validation.api)
}
