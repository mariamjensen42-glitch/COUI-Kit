import org.jetbrains.kotlin.compose.compiler.gradle.ComposeCompilerGradlePluginExtension

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.maven.publish) apply false
    alias(libs.plugins.dokka) apply false
}

if (providers.gradleProperty("coui.composeCompilerReports").orNull == "true") {
    subprojects {
        pluginManager.withPlugin("org.jetbrains.kotlin.plugin.compose") {
            extensions.configure<ComposeCompilerGradlePluginExtension> {
                val destination = layout.buildDirectory.dir("reports/compose-compiler")
                reportsDestination.set(destination)
                metricsDestination.set(destination)
            }
        }
    }
}

tasks.register<JavaExec>("dumpPublishedAbi") {
    group = "verification"
    description = "从三个库本地发行 AAR 提取 JVM ABI"

    val source = layout.projectDirectory.file(".github/scripts/DumpPublishedAbi.java").asFile
    val destination = layout.buildDirectory.dir("reports/published-abi").get().asFile
    val groupPath = providers.gradleProperty("GROUP").get().replace('.', '/')
    val version = providers.gradleProperty("VERSION_NAME").get()

    val kotlinVersion = libs.versions.kotlin.get()
    classpath = configurations.detachedConfiguration(
        dependencies.create("org.jetbrains.kotlin:abi-tools-api:$kotlinVersion"),
        dependencies.create("org.jetbrains.kotlin:abi-tools-embeddable:$kotlinVersion"),
        dependencies.create("org.jetbrains.kotlin:kotlin-stdlib:$kotlinVersion"),
    )
    mainClass.set(source.absolutePath)
    inputs.file(source)
    outputs.dir(destination)
    args(destination.absolutePath)

    for (module in listOf("coui", "coui-material3", "coui-icons")) {
        dependsOn(":$module:publishAllPublicationsToLocalRepository")
        val publication = layout.projectDirectory.dir("$module/build/repository/$groupPath/$module/$version")
        inputs.files(fileTree(publication) { include("*.aar", "maven-metadata.xml") })
        args(module, publication.asFile.absolutePath)
    }
}
