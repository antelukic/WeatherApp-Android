package com.lukic.weatherapp

import com.android.build.api.dsl.Lint
import org.gradle.api.Project

/**
 * Strict Android Lint setup shared by every Android module.
 */
internal fun Project.configureLint(lint: Lint) = lint.apply {
    abortOnError = true
    warningsAsErrors = true
    checkReleaseBuilds = true
    checkDependencies = false
    targetSdk = libs.version("androidTargetSdk").toInt()
    disable += setOf(
        // Dependency/AGP/SDK upgrades are handled deliberately, not by failing the build.
        "AndroidGradlePluginVersion",
        "GradleDependency",
        "NewerVersionAvailable",
        "OldTargetApi",
    )
}
