plugins {
    alias(libs.plugins.weatherapp.android.library)
    alias(libs.plugins.weatherapp.android.library.compose)
    alias(libs.plugins.screenshot)
}

android {
    namespace = "com.lukic.weatherapp.core.ui"
    experimentalProperties["android.experimental.enableScreenshotTest"] = true
}

dependencies {
    api(projects.core.designsystem)
    api(projects.core.model)

    implementation(libs.androidx.core.ktx)
    implementation(libs.kotlinx.collections.immutable)

    screenshotTestImplementation(libs.androidx.compose.ui.tooling)
    screenshotTestImplementation(libs.screenshot.validation.api)
}
