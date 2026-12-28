stonecutter active "26.4.1-fabric"

plugins {
    id("net.fabricmc.fabric-loom-remap") version "1.20.2" apply false
    id("net.fabricmc.fabric-loom") version "1.20.2" apply false
}

stonecutter parameters {
    val (version, loader) = current.project.split('-', limit = 2)

    properties {
        tags(version, loader)
    }
}

// ./gradlew release builds every jar and puts the finished ones in build/release.
val cleanRelease = tasks.register<Delete>("cleanRelease") {
    delete(layout.buildDirectory.dir("release"))
}

tasks.register("release") {
    group = "build"
    description = "Builds every Paper, Fabric, NeoForge and Forge jar into build/release."
    dependsOn(":paper:releaseJar")
    dependsOn(subprojects.filter { it.name.endsWith("-fabric") || it.name.endsWith("-neoforge") || it.name.endsWith("-forge") }.map { "${it.path}:releaseJar" })
}
