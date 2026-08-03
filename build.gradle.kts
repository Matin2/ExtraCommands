plugins {
	alias(libs.plugins.kotlin.jvm)
	alias(libs.plugins.kotlin.lombok)
	alias(libs.plugins.kotlin.serialization)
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
	maven("https://repo.momirealms.net/releases/")
	maven("https://mvn.lumine.io/repository/maven-public/")
}

dependencies {
	compileOnly(libs.paper)
	compileOnly(libs.mcore)
	compileOnly(libs.nexo)
	compileOnly(libs.bundles.craftengine)
	compileOnly(libs.mythic)
	compileOnly(files("libs/Score.jar"))
	compileOnly(libs.bundles.commandapi)
}

tasks.processResources {
	val version = "version" to version.toString()
	inputs.properties(version)
	filteringCharset = "UTF-8"
	filesMatching("paper-plugin.yml") { expand(version) }
}

kotlin {
	jvmToolchain(libs.versions.java.get().toInt())
	compilerOptions.freeCompilerArgs.addAll(
		"-Xcompanion-blocks-and-extensions",
		"-Xexplicit-type-arguments",
		"-Xcollection-literals",
		"-Xcontext-sensitive-resolution",
		"-Xname-based-destructuring=complete"
	)
}
