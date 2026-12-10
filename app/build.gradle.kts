plugins {
    alias(libs.plugins.weatherapp.android.application)
    alias(libs.plugins.weatherapp.android.application.compose)
    alias(libs.plugins.weatherapp.hilt)
    alias(libs.plugins.aboutlibraries.android)
    alias(libs.plugins.baselineprofile)
}

android {
    namespace = "com.lukic.weatherapp"

    defaultConfig {
        applicationId = "com.lukic.weatherapp"
        versionCode = 1
        versionName = "1.0"
    }

    buildFeatures {
        // The version name is shown in settings.
        buildConfig = true
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

baselineProfile {
    // Uses the generated startup profile too: the code run at launch is put first in the dex files, so it's
    // read in one go instead of scattered page by page.
    dexLayoutOptimization = true
}

// Lists the app's open-source libraries and their licenses for the licenses screen, per build variant.
aboutLibraries {
    collect {
        // Manual entries, e.g. the Material Symbols icons copied into the app.
        configPath = file("aboutlibraries")
    }
    export {
        // Only what the screen shows; keeps the generated resource small.
        excludeFields.addAll("description", "developers", "organization", "scm", "funding")
    }
}

dependencies {
    baselineProfile(projects.baselineprofile)

    implementation(projects.core.data)
    implementation(projects.core.designsystem)
    implementation(projects.core.notifications)
    implementation(projects.core.ui)

    implementation(projects.feature.city)
    implementation(projects.feature.home)
    implementation(projects.feature.search)
    implementation(projects.feature.settings)
    implementation(projects.feature.widget)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)
    // Installs the Baseline Profile on devices where the Play Store doesn't (e.g. sideloaded builds).
    implementation(libs.androidx.profileinstaller)

    testImplementation(libs.junit4)
}
