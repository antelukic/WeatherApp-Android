plugins {
    alias(libs.plugins.weatherapp.android.application)
    alias(libs.plugins.weatherapp.android.application.compose)
    alias(libs.plugins.weatherapp.hilt)
    alias(libs.plugins.aboutlibraries.android)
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
    implementation(libs.androidx.hilt.work)
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.navigation3)
    implementation(libs.androidx.navigation3.runtime)
    implementation(libs.androidx.navigation3.ui)

    testImplementation(libs.junit4)
}
