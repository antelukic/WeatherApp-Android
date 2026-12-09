plugins {
    alias(libs.plugins.weatherapp.android.feature)
    alias(libs.plugins.screenshot)
}

android {
    namespace = "com.lukic.weatherapp.feature.settings"
    experimentalProperties["android.experimental.enableScreenshotTest"] = true
}

dependencies {
    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
    screenshotTestImplementation(libs.screenshot.validation.api)
}
