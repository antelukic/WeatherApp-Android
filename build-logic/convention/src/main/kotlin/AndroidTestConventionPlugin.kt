import com.android.build.api.dsl.TestExtension
import com.lukic.weatherapp.configureKotlinAndroid
import com.lukic.weatherapp.configureLint
import com.lukic.weatherapp.libs
import com.lukic.weatherapp.version
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

/** A test-only module that drives the app from outside, such as the Baseline Profile generator. */
class AndroidTestConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.android.test")
            apply(plugin = "weatherapp.detekt")

            extensions.configure<TestExtension> {
                configureKotlinAndroid(this)
                defaultConfig.targetSdk = libs.version("androidTargetSdk").toInt()
                configureLint(lint)
            }
        }
    }
}
