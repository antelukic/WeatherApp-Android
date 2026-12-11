import com.google.firebase.appdistribution.gradle.firebaseAppDistribution
import java.io.StringReader
import java.util.Properties

plugins {
    alias(libs.plugins.weatherapp.android.application)
    alias(libs.plugins.weatherapp.android.application.compose)
    alias(libs.plugins.weatherapp.hilt)
    alias(libs.plugins.aboutlibraries.android)
    alias(libs.plugins.baselineprofile)
    alias(libs.plugins.firebase.appdistribution)
}

// The release signing key, from keystore.properties in the project root (kept out of git):
// storeFile, storePassword, keyAlias and keyPassword. Without it, release builds are left unsigned.
// The app's ID in Firebase (FIREBASE_APP_ID in local.properties), for uploading testing builds.
val firebaseAppId: String? = providers
    .fileContents(isolated.rootProject.projectDirectory.file("local.properties"))
    .asText
    .map { text -> Properties().apply { load(StringReader(text)) }.getProperty("FIREBASE_APP_ID").orEmpty() }
    .orNull
    ?.takeIf { it.isNotBlank() }

val releaseSigning: Properties? = providers
    .fileContents(isolated.rootProject.projectDirectory.file("keystore.properties"))
    .asText
    .map { text -> Properties().apply { load(StringReader(text)) } }
    .orNull

android {
    namespace = "com.lukic.weatherapp"

    signingConfigs {
        if (releaseSigning != null) {
            create("release") {
                fun property(name: String) =
                    requireNotNull(releaseSigning.getProperty(name)?.takeIf { it.isNotBlank() }) {
                        "$name is missing from keystore.properties."
                    }
                storeFile = rootProject.file(property("storeFile"))
                storePassword = property("storePassword")
                keyAlias = property("keyAlias")
                keyPassword = property("keyPassword")
            }
        }
    }

    defaultConfig {
        applicationId = "com.lukic.weatherapp"
        versionCode = 1
        versionName = "1.0"
    }

    androidResources {
        // Lists the languages below in the system's per-app language setting (Android 13+).
        generateLocaleConfig = true
        // Only these languages ship, so library text (dialog buttons, the time picker) never mixes with English
        // on a phone set to another language.
        localeFilters += listOf("en", "hr", "de", "es", "it", "fr")
    }

    buildFeatures {
        // The version name is shown in settings.
        buildConfig = true
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.findByName("release")
            // Sends the signed APK to the testers group: ./gradlew distributeRelease
            firebaseAppDistribution {
                artifactType = "APK"
                firebaseAppId?.let { appId = it }
                groups = "testers"
                releaseNotesFile = rootProject.file("firebase/release-notes.txt").path
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
}

// Builds the signed release APK and sends it to the testers group in Firebase App Distribution, with the notes in
// firebase/release-notes.txt. Raise versionCode first, or testers can't install it over the previous build.
tasks.register("distributeRelease") {
    group = "distribution"
    description = "Builds the signed release APK and uploads it to Firebase App Distribution."
    dependsOn("assembleRelease", "appDistributionUploadRelease")
}

tasks.matching { it.name == "appDistributionUploadRelease" }.configureEach {
    mustRunAfter("assembleRelease")
    val isSigned = releaseSigning != null
    doFirst {
        check(isSigned) { "The release APK isn't signed: add keystore.properties (see app/build.gradle.kts)." }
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
