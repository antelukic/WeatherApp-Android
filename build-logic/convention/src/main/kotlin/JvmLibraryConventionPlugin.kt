import com.android.build.api.dsl.Lint
import com.lukic.weatherapp.configureKotlinJvm
import com.lukic.weatherapp.configureLint
import com.lukic.weatherapp.library
import com.lukic.weatherapp.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies

class JvmLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "org.jetbrains.kotlin.jvm")
            apply(plugin = "weatherapp.detekt")
            apply(plugin = "com.android.lint")
            configureKotlinJvm()
            extensions.configure<Lint> { configureLint(this) }

            dependencies {
                add("testImplementation", libs.library("junit4"))
                add("testImplementation", libs.library("kotlinx-coroutines-test"))
                add("testImplementation", libs.library("turbine"))
            }
        }
    }
}
