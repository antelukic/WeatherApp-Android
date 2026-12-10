plugins {
    alias(libs.plugins.weatherapp.android.test)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.lukic.weatherapp.baselineprofile"
    targetProjectPath = ":app"

    defaultConfig {
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

// Generates on the connected device or emulator (Android 13+ needs no root): ./gradlew :app:generateBaselineProfile
baselineProfile {
    useConnectedDevices = true
}

androidComponents {
    onVariants { variant ->
        // Tells the tests which app to drive: the application id of the APK this module tests.
        val artifactsLoader = variant.artifacts.getBuiltArtifactsLoader()
        variant.instrumentationRunnerArguments.put(
            "targetAppId",
            variant.testedApks.map { artifactsLoader.load(it)?.applicationId.orEmpty() },
        )
    }
}

dependencies {
    implementation(libs.androidx.benchmark.macro.junit4)
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.androidx.test.runner)
    implementation(libs.androidx.test.uiautomator)
}
