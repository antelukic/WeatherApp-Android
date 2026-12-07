package com.lukic.weatherapp

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.Project
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension

/**
 * Enables Jetpack Compose for an Android module and adds the BOM-managed basics.
 */
internal fun Project.configureAndroidCompose(commonExtension: CommonExtension) {
    commonExtension.apply {
        buildFeatures.compose = true
    }

    dependencies {
        val bom = libs.library("androidx-compose-bom")
        add("implementation", platform(bom))
        add("androidTestImplementation", platform(bom))
        add("implementation", libs.library("androidx-compose-ui-tooling-preview"))
        add("debugImplementation", libs.library("androidx-compose-ui-tooling"))
    }

    extensions.configure<ComposeCompilerGradlePluginExtension> {
        // Opt-in reports: ./gradlew assembleRelease -PenableComposeCompilerReports=true
        val enableReports = providers.gradleProperty("enableComposeCompilerReports")
            .map(String::toBoolean)
            .orElse(false)
        val reportsDir = layout.buildDirectory.dir("compose-reports")
        reportsDestination.set(reportsDir.zip(enableReports) { dir, enabled -> dir.takeIf { enabled } })
        metricsDestination.set(reportsDir.zip(enableReports) { dir, enabled -> dir.takeIf { enabled } })

        stabilityConfigurationFiles.add(
            isolated.rootProject.projectDirectory.file("compose_compiler_config.conf"),
        )
    }
}
