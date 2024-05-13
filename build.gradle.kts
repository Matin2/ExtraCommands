plugins {
    kotlin("jvm") version "1.9.24"
    id("io.papermc.paperweight.userdev") version "1.7.1"
}

group = "com.github.Matin2"
version = "1.0"

repositories {
    mavenCentral()
    gradlePluginPortal()
    flatDir {
        dirs("libs")
    }
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.oraxen.com/snapshots/")
    maven("https://mvn.lumine.io/repository/maven-public/")
    maven("https://jitpack.io")
}

dependencies {
    paperweight.paperDevBundle("1.20.6-R0.1-SNAPSHOT")
    compileOnly("com.github.Matin2:MCore:758ec7dbac")
    compileOnly("io.th0rgal:oraxen:2.0-SNAPSHOT")
    compileOnly("io.lumine:Mythic-Dist:5.4.0-SNAPSHOT")
    compileOnly("com.ssomar.score:SCore:4.24.5.5")
}

tasks.register<Copy>("renameJar") {
    dependsOn("jar")
    from(layout.buildDirectory.dir("libs"))
    into(layout.buildDirectory.dir("libs"))
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    rename("(.+)-${project.version}-dev.jar", "$1.jar")
}

tasks.register<Delete>("deleteJar") {
    dependsOn("renameJar")
    delete(fileTree(layout.buildDirectory.dir("libs")).matching {
        include("**-dev**.jar")
    })
}

tasks.build {
    paperweight.reobfArtifactConfiguration = io.papermc.paperweight.userdev.ReobfArtifactConfiguration.MOJANG_PRODUCTION
    finalizedBy("deleteJar")
}

val javaVersion = 21

java {
    val languageVersion = JavaVersion.toVersion(javaVersion)
    toolchain.languageVersion.set(JavaLanguageVersion.of(javaVersion))
    sourceCompatibility = languageVersion
    targetCompatibility = languageVersion
}

tasks.processResources {
    val ver = mapOf("version" to version)
    inputs.properties(ver)
    filteringCharset = "UTF-8"
    filesMatching("plugin.yml") {
        expand(ver)
    }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}

kotlin {
    jvmToolchain(javaVersion)
}