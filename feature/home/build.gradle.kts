plugins {
    alias(libs.plugins.weatherapp.android.feature)
    alias(libs.plugins.screenshot)
}

android {
    namespace = "com.lukic.weatherapp.feature.home"
    experimentalProperties["android.experimental.enableScreenshotTest"] = true
}

dependencies {
    implementation(projects.feature.city)

    implementation(libs.androidx.activity.compose)

    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
    screenshotTestImplementation(libs.screenshot.validation.api)
}
