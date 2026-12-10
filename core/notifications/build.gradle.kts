plugins {
    alias(libs.plugins.weatherapp.android.library)
    alias(libs.plugins.weatherapp.hilt)
}

android {
    namespace = "com.lukic.weatherapp.core.notifications"
}

dependencies {
    implementation(projects.core.common)
    implementation(projects.core.domain)
    // Condition names and unit formats shared with the screens; its Compose libraries need the BOM's versions.
    implementation(projects.core.ui)
    implementation(platform(libs.androidx.compose.bom))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.work.runtime.ktx)
    ksp(libs.androidx.hilt.compiler)

    testImplementation(libs.mockk)

    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.work.testing)
}
