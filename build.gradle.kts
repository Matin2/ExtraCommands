import org.jetbrains.kotlin.gradle.internal.config.LanguageFeature

plugins {
	alias(libs.plugins.kotlin.jvm)
	alias(libs.plugins.kotlin.serialization)
	`version-catalog`
	idea
}

group = "me.matin"
version = "1.0"

repositories {
    mavenCentral()
    gradlePluginPortal()
    flatDir { dirs("libs") }
    maven("https://repo.papermc.io/repository/maven-public/")
	maven("https://repo.nexomc.com/releases")
    maven("https://mvn.lumine.io/repository/maven-public/")
    maven("https://jitpack.io")
}

dependencies {
	compileOnly(fileTree("libs"))
	compileOnly(libs.paper)
	compileOnly(libs.nexo)
	compileOnly(libs.mythic)
	compileOnly(libs.commandapi.core)
	implementation(libs.commandapi.kotlin)
	
	compileOnly(kotlin("stdlib"))
	compileOnly(kotlin("reflect"))
	compileOnly(libs.bundles.kotlinx)
}
val javaVersion = 21

tasks.processResources {
	val versions = mapOf(
		"version" to version.toString().replaceAfter('-', "SNAPSHOT"),
		"kotlin" to libs.versions.kotlin.get(),
		"coroutines" to libs.versions.kotlinx.coroutines.get(),
		"serialization" to libs.versions.kotlinx.serialization.get(),
	)
	inputs.properties(versions)
	filteringCharset = "UTF-8"
	filesMatching("plugin.yml") { expand(versions) }
}

tasks.compileJava {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}

tasks.jar { manifest { attributes["paperweight-mappings-namespace"] = "mojang" } }

kotlin {
    jvmToolchain(javaVersion)
	val features = setOf(
		LanguageFeature.ExplicitBackingFields,
		LanguageFeature.ContextParameters
	)
	compilerOptions {
		sourceSets.all { features.forEach { languageSettings.enableLanguageFeature(it.name) } }
	}
}