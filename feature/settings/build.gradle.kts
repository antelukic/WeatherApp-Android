plugins {
    alias(libs.plugins.weatherapp.android.feature)
    alias(libs.plugins.screenshot)
}

android {
    namespace = "com.lukic.weatherapp.feature.settings"
    experimentalProperties["android.experimental.enableScreenshotTest"] = true
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.notifications)
    implementation(libs.aboutlibraries.core)
    implementation(libs.androidx.activity.compose)

    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
    screenshotTestImplementation(libs.screenshot.validation.api)
}
