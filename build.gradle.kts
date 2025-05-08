import org.jetbrains.kotlin.gradle.internal.config.LanguageFeature

plugins {
	kotlin("jvm") version "2.1.20"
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
	compileOnly("io.papermc.paper:paper-api:1.21.4-R0.1-SNAPSHOT")
//	compileOnly(fileTree("libs"))
	compileOnly("me.matin:mcore")
	compileOnly("com.ssomar:score")
	compileOnly("com.nexomc:nexo:1.4.0")
	compileOnly("io.lumine:Mythic-Dist:5.8.0")
	
	compileOnly(kotlin("stdlib"))
	compileOnly(kotlin("reflect"))
}

val kotlinVersion = "2.1.20"
val javaVersion = 21

tasks.processResources {
	val ver = "version" to version.toString().replaceAfter('-', "SNAPSHOT")
	val kotlinVer = "kotlin_version" to kotlinVersion
	inputs.properties(ver, kotlinVer)
	filteringCharset = "UTF-8"
	filesMatching("plugin.yml") { expand(ver, kotlinVer) }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}

kotlin {
    jvmToolchain(javaVersion)
	val features = setOf(
		LanguageFeature.WhenGuards,
		LanguageFeature.BreakContinueInInlineLambdas
	)
	compilerOptions {
		sourceSets.all { features.forEach { languageSettings.enableLanguageFeature(it.name) } }
	}
}