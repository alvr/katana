package dev.alvr.katana.buildlogic.mp

import com.android.build.api.dsl.ApplicationBuildType
import com.android.build.api.dsl.ApplicationExtension
import dev.alvr.katana.buildlogic.KatanaConfiguration
import dev.alvr.katana.buildlogic.commonExtensions
import dev.alvr.katana.buildlogic.commonTasks
import dev.alvr.katana.buildlogic.configure
import dev.alvr.katana.buildlogic.configureAndroid
import dev.zacsweers.metro.gradle.MetroPluginExtension
import java.io.FileInputStream
import java.util.Properties
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

internal class KatanaAppPlugin : Plugin<Project> {

    override fun apply(target: Project) =
        with(target) {
            apply(plugin = "com.android.application")
            apply(plugin = "katana.detekt")
            apply(plugin = "androidx.baselineprofile")
            apply(plugin = "org.jetbrains.kotlin.plugin.compose")
            apply(plugin = "com.github.skydoves.compose.stability.analyzer")
            apply(plugin = "dev.zacsweers.metro")

            with(extensions) {
                commonExtensions()
                configure<ApplicationExtension> { configureAndroid() }
                configure<MetroPluginExtension> { configure() }
            }

            tasks.commonTasks()
        }

    @Suppress("StringLiteralDuplication")
    context(project: Project)
    private fun ApplicationExtension.configureAndroid() {
        fun ApplicationBuildType.configure(isDebug: Boolean) {
            isDebuggable = isDebug
            isDefault = isDebug
            isMinifyEnabled = !isDebug
            isShrinkResources = !isDebug
            enableUnitTestCoverage = isDebug
        }

        configureAndroid(KatanaConfiguration.PackageName)

        buildFeatures.resValues = true
        compileOptions.isCoreLibraryDesugaringEnabled = true
        defaultConfig.applicationId = KatanaConfiguration.PackageName
        lint.abortOnError = false

        with(packaging.resources.excludes) {
            add("/META-INF/{AL2.0,LGPL2.1}")
            add("DebugProbesKt.bin")
        }

        signingConfigs {
            register("release") {
                val props =
                    Properties().also { p ->
                        runCatching {
                            FileInputStream(project.rootProject.file("local.properties")).use { f -> p.load(f) }
                        }
                    }

                enableV3Signing = true
                enableV4Signing = true

                keyAlias = props["signingAlias", "SIGNING_ALIAS"]
                keyPassword = props["signingAliasPass", "SIGNING_ALIAS_PASS"]
                storeFile = props["signingFile", "SIGNING_FILE"]?.let { project.rootProject.file(it) }
                storePassword = props["signingFilePass", "SIGNING_FILE_PASS"]
            }
        }

        buildTypes {
            debug {
                applicationIdSuffix = ".dev"
                versionNameSuffix = "-dev"

                configure(isDebug = true)
                resValue("string", "app_name", "Katana Dev")
            }

            release {
                configure(isDebug = false)

                proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")

                signingConfig = signingConfigs.getByName("release")
                resValue("string", "app_name", "Katana")
            }

            register("beta") {
                initWith(getByName("release"))
                matchingFallbacks.add("release")

                applicationIdSuffix = ".beta"
                versionNameSuffix = "-beta"
                resValue("string", "app_name", "Katana Beta")
            }
        }
    }

    private operator fun Properties.get(key: String, env: String) = getOrElse(key) { System.getenv(env) } as? String
}
