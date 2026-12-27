plugins {
    java
    id("xyz.jpenilla.run-paper") version "3.2.0"
}

evaluationDependsOn(":core")

val modId = providers.gradleProperty("mod_id").get()
val modName = providers.gradleProperty("mod_name").get()
val modVersion = providers.gradleProperty("mod_version").get()

version = modVersion
base.archivesName.set("$modId-paper")

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {
    compileOnly("io.papermc.paper:paper-api:1.21.1-R0.1-SNAPSHOT")
    implementation(project(":core"))
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

tasks.processResources {
    val properties = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_version" to modVersion
    )
    inputs.properties(properties)
    filesMatching("plugin.yml") {
        expand(properties)
    }
}

tasks.named<Jar>("jar") {
    val coreShadowJar = project(":core").tasks.named<Jar>("shadowJar")
    dependsOn(coreShadowJar)
    from(coreShadowJar.map { zipTree(it.archiveFile.get().asFile) })
}

val pluginJar = tasks.named<Jar>("jar").flatMap { it.archiveFile }

tasks.register<xyz.jpenilla.runpaper.task.RunServer>("runPaper1211") {
    minecraftVersion("1.21.1")
    runDirectory(rootProject.file("run/paper/1.21.1"))
    pluginJars(pluginJar)
    javaLauncher = javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

tasks.register<xyz.jpenilla.runpaper.task.RunServer>("runPaper2641") {
    minecraftVersion("26.4.1")
    runDirectory(rootProject.file("run/paper/26.4.1"))
    pluginJars(pluginJar)
    javaLauncher = javaToolchains.launcherFor {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}
