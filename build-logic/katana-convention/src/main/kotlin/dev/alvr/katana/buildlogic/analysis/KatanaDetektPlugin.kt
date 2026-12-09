package dev.alvr.katana.buildlogic.analysis

import dev.alvr.katana.buildlogic.KatanaConfiguration
import dev.alvr.katana.buildlogic.catalogLib
import dev.alvr.katana.buildlogic.detekt
import dev.detekt.gradle.Detekt
import dev.detekt.gradle.extensions.DetektExtension
import dev.detekt.gradle.report.ReportMergeTask
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.named
import org.gradle.kotlin.dsl.register
import org.gradle.kotlin.dsl.withType
import org.jetbrains.kotlin.gradle.dsl.KotlinMultiplatformExtension
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

internal class KatanaDetektPlugin : Plugin<Project> {

    override fun apply(target: Project) =
        with(target) {
            configureDetekt()
            excludeGeneratedSources()

            if (project == rootProject) {
                registerRootTasks()
            } else {
                joinRootAggregator()
            }
        }

    private fun Project.configureDetekt() {
        apply(plugin = "dev.detekt")

        extensions.configure<DetektExtension> {
            config.setFrom(rootProject.file(CONFIG_FILE))
            buildUponDefaultConfig.set(true)
            autoCorrect.set(true)
            ignoreFailures.set(false)
            parallel.set(true)
        }

        val reportPrefix = if (project == rootProject) ROOT else path.removePrefix(":").replace(':', '-')

        tasks.withType<Detekt>().configureEach {
            jvmTarget.set(KatanaConfiguration.JvmTargetStr)
            basePath.set(rootProject.layout.projectDirectory.asFile.absolutePath)

            mustRunAfter(":spotlessCheck")
            reports {
                html.required.set(true)

                sarif.required.set(true)
                sarif.outputLocation.set(
                    rootProject.layout.buildDirectory.file("reports/detekt/$reportPrefix-$name.sarif"),
                )

                checkstyle.required.set(true)
                checkstyle.outputLocation.set(
                    rootProject.layout.buildDirectory.file("reports/detekt/$reportPrefix-$name.xml"),
                )
            }
        }

        dependencies {
            detekt(catalogLib("detekt-compose"))
            detekt(catalogLib("detekt-compose2"))
            detekt(catalogLib("detekt-rules"))
        }
    }

    private fun Project.excludeGeneratedSources() = afterEvaluate {
        tasks.withType<Detekt>().configureEach {
            setSource(source.filter { file -> IGNORED_PATHS.none { file.invariantSeparatorsPath.contains(it) } })
        }
    }

    private fun Project.registerRootTasks() {
        val buildScripts =
            tasks.register<Detekt>(DETEKT_BUILD_SCRIPTS) {
                description = "Runs detekt on the Gradle build scripts and the build logic"
                setSource(files(projectDir))
                include("**/*.kts", "$BUILD_LOGIC/**/*.kt")
                exclude("**/build/**", "**/resources/**")
            }

        // code scanning rejects several SARIF runs with the same category, so every report is merged into one run
        val mergeSarif =
            tasks.register<ReportMergeTask>(MERGE_SARIF) {
                description = "Merges the detekt SARIF reports of every module into a single run"
                output.set(layout.buildDirectory.file("reports/detekt/detekt.sarif"))
                input.from(buildScripts.map { it.reports.sarif.outputLocation })
            }

        tasks.register(DETEKT_ALL) {
            group = "verification"
            description = "Runs detekt on every module, with type resolution wherever the target supports it"
            dependsOn("spotlessCheck", buildScripts, mergeSarif)
        }
    }

    private fun Project.joinRootAggregator() = afterEvaluate {
        val multiplatform = extensions.findByType(KotlinMultiplatformExtension::class.java)
        val coveredSourceSetTasks = coveredSourceSetTasks()

        val analysisTasks =
            tasks.withType<Detekt>().matching { task ->
                when {
                    task.name == DETEKT -> false
                    multiplatform == null -> !task.name.endsWith(SOURCE_SET_SUFFIX)
                    else -> task.name !in coveredSourceSetTasks
                }
            }

        val mergeSarif = rootProject.tasks.named<ReportMergeTask>(MERGE_SARIF)
        analysisTasks.configureEach {
            val sarif = reports.sarif.outputLocation
            mergeSarif.configure { input.from(sarif) }
        }

        rootProject.tasks.named(DETEKT_ALL).configure { dependsOn(analysisTasks) }
    }

    private fun Project.coveredSourceSetTasks(): Set<String> {
        val multiplatform = extensions.findByType(KotlinMultiplatformExtension::class.java) ?: return emptySet()

        return multiplatform.targets
            .filter { it.platformType == KotlinPlatformType.jvm || it.platformType == KotlinPlatformType.androidJvm }
            .flatMap { target -> target.compilations.flatMap { it.allKotlinSourceSets } }
            .map { sourceSet -> "$DETEKT${sourceSet.name.replaceFirstChar { it.uppercase() }}SourceSet" }
            .toSet()
    }

    private companion object {
        const val CONFIG_FILE = "gradle/config/detekt.yml"
        const val BUILD_LOGIC = "build-logic"
        const val DETEKT = "detekt"
        const val DETEKT_ALL = "detektAll"
        const val DETEKT_BUILD_SCRIPTS = "detektBuildScripts"
        const val MERGE_SARIF = "mergeDetektSarif"
        const val ROOT = "root"
        const val SOURCE_SET_SUFFIX = "SourceSet"
        val IGNORED_PATHS = listOf("/build/", "/resources/")
    }
}
