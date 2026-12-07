import com.lukic.weatherapp.library
import com.lukic.weatherapp.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies

/**
 * Applies Hilt with KSP. Pure JVM modules only get `hilt-core` (javax.inject + @Module support),
 * Android modules get the full Hilt Gradle plugin.
 */
class HiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.google.devtools.ksp")

            dependencies {
                add("ksp", libs.library("hilt-compiler"))
            }

            pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
                dependencies {
                    add("implementation", libs.library("hilt-core"))
                }
            }

            pluginManager.withPlugin("com.android.base") {
                apply(plugin = "com.google.dagger.hilt.android")
                dependencies {
                    add("implementation", libs.library("hilt-android"))
                }
            }
        }
    }
}
