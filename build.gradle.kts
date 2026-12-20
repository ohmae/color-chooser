import nl.littlerobots.vcu.plugin.resolver.VersionSelectors
import nl.littlerobots.vcu.plugin.versionCatalogUpdate

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.kotlinCompose) apply false
    alias(libs.plugins.dokka)
    alias(libs.plugins.vanniktechMavenPublish) apply false
    alias(libs.plugins.navigationSafeArgs) apply false
    alias(libs.plugins.dependencyGuard) apply false
    alias(libs.plugins.kotlinxValidator) apply false
    alias(libs.plugins.versionCatalogUpdate)
}

buildscript {
    dependencies {
        classpath(libs.kotlinGradlePlugin)
    }
}

dependencies {
    val dokkaPluginId = libs.plugins.chooser.documentationDokka.get().pluginId
    subprojects {
        plugins.withId(dokkaPluginId) {
            dokka(this@subprojects)
        }
    }
}

dokka {
    basePublicationsDirectory.set(File(projectDir, "docs/dokka"))
}

versionCatalogUpdate {
    versionSelector(VersionSelectors.STABLE)
}

val ktlint: Configuration = configurations.create("ktlint") {
    isCanBeConsumed = false
    isCanBeResolved = true
    attributes {
        attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
        attribute(Category.CATEGORY_ATTRIBUTE, objects.named(Category.LIBRARY))
        attribute(Usage.USAGE_ATTRIBUTE, objects.named(Usage.JAVA_RUNTIME))
        attribute(
            TargetJvmEnvironment.TARGET_JVM_ENVIRONMENT_ATTRIBUTE,
            objects.named(TargetJvmEnvironment.STANDARD_JVM),
        )
    }
}

dependencies {
    ktlint(libs.ktlint)
}

tasks.register<JavaExec>("ktlint") {
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    description = "Check Kotlin code style"
    classpath = ktlint
    mainClass.set("io.github.ktlint.core.Main")
    args(
        "**/src/**/*.kt",
        "**.kts",
        "!**/build/**",
    )
    isIgnoreExitValue = true
}

tasks.register<JavaExec>("ktlintFormat") {
    group = LifecycleBasePlugin.VERIFICATION_GROUP
    description = "Check Kotlin code style and format"
    classpath = ktlint
    mainClass.set("io.github.ktlint.core.Main")
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
    args(
        "-F",
        "**/src/**/*.kt",
        "**.kts",
        "!**/build/**",
    )
    isIgnoreExitValue = true
}
