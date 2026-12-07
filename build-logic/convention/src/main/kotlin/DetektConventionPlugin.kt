import com.lukic.weatherapp.library
import com.lukic.weatherapp.libs
import io.gitlab.arturbosch.detekt.Detekt
import io.gitlab.arturbosch.detekt.extensions.DetektExtension
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.withType

/**
 * Static analysis with Detekt + Compose rules. Run with `./gradlew detekt`.
 */
class DetektConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "io.gitlab.arturbosch.detekt")

            extensions.configure<DetektExtension> {
                buildUponDefaultConfig = true
                parallel = true
                config.setFrom(isolated.rootProject.projectDirectory.file("config/detekt/detekt.yml"))
                source.setFrom(
                    "src/main/kotlin",
                    "src/main/java",
                    "src/test/kotlin",
                    "src/androidTest/kotlin",
                    "src/screenshotTest/kotlin",
                )
            }

            tasks.withType<Detekt>().configureEach {
                jvmTarget = "17"
                reports {
                    html.required.set(true)
                    sarif.required.set(true)
                    xml.required.set(false)
                    txt.required.set(false)
                    md.required.set(false)
                }
            }

            dependencies {
                add("detektPlugins", libs.library("compose-rules-detekt"))
            }

            // Detekt 1.23.x embeds its own Kotlin compiler; keep it from being upgraded
            // to the project's Kotlin version, which it is not binary compatible with.
            configurations.matching { it.name == "detekt" }.configureEach {
                resolutionStrategy.eachDependency {
                    if (requested.group == "org.jetbrains.kotlin") {
                        useVersion(DETEKT_KOTLIN_VERSION)
                    }
                }
            }
        }
    }

    private companion object {
        const val DETEKT_KOTLIN_VERSION = "2.0.21"
    }
}
