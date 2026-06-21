plugins {
	alias(libs.plugins.kotlin.jvm)
	alias(libs.plugins.kotlin.lombok)
	alias(libs.plugins.kotlin.serialization)
	alias(libs.plugins.koin)
	`version-catalog`
	idea
}

group = "com.github.matin2"
version = "1.0-dev"

repositories {
	mavenLocal()
	mavenCentral()
	gradlePluginPortal()
	maven("https://repo.papermc.io/repository/maven-public/")
	maven("https://repo.nexomc.com/releases")
	maven("https://mvn.lumine.io/repository/maven-public/")
}

dependencies {
	compileOnly(libs.paper)
	compileOnly(libs.mcore)
	compileOnly(libs.nexo)
	compileOnly(libs.mythic)
	compileOnly(files("libs/Score.jar"))
	compileOnly(libs.commandapi.core)
	implementation(libs.commandapi.kotlin)
	
	compileOnly(kotlin("stdlib"))
	compileOnly(kotlin("reflect"))
	compileOnly(libs.bundles.kotlinx)
}

tasks.processResources {
	mapOf(
		"version" to version.toString(),
		"kotlin" to libs.versions.kotlin.get(),
		"coroutines" to libs.versions.kotlinx.coroutines.get(),
		"serialization" to libs.versions.kotlinx.serialization.get()
	).let {
		inputs.properties(it)
		filteringCharset = "UTF-8"
		filesMatching("plugin.yml") { expand(it) }
	}
}

kotlin {
	jvmToolchain(libs.versions.java.get().toInt())
	compilerOptions.freeCompilerArgs.addAll(
		"-XXLanguage:+CompanionBlocksAndExtensions",
		"-Xexplicit-type-arguments",
		"-Xcollection-literals",
		"-Xcontext-sensitive-resolution",
		"-Xname-based-destructuring=complete"
	)
}
