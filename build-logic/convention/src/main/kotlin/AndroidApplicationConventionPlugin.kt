import com.android.build.api.dsl.ApplicationExtension
import com.lukic.weatherapp.configureKotlinAndroid
import com.lukic.weatherapp.configureLint
import com.lukic.weatherapp.libs
import com.lukic.weatherapp.version
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.android.application")
            apply(plugin = "weatherapp.detekt")

            extensions.configure<ApplicationExtension> {
                configureKotlinAndroid(this)
                defaultConfig.targetSdk = libs.version("androidTargetSdk").toInt()
                defaultConfig.testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
                testOptions.animationsDisabled = true
                configureLint(lint)
                // The app module runs lint across all project modules it depends on.
                lint.checkDependencies = true
            }
        }
    }
}
