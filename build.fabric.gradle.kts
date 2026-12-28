plugins {
    id("dev.kikugie.loom-back-compat") version "0.4.3"
}

evaluationDependsOn(":core")

val minecraftVersion = sc.current.version
// Minecraft 1.21.x runs on Java 21; 26.1 and later need Java 25.
val javaVersion = if (minecraftVersion.startsWith("1.")) 21 else 25
val mcMin = sc.properties["mc.min"]
val mcMax = sc.properties["mc.max"]
val fabricRunDirectory = rootProject.file("run/fabric/${project.name.removeSuffix("-fabric")}")
val modId = providers.gradleProperty("mod_id").get()
val modName = providers.gradleProperty("mod_name").get()
val modVersion = providers.gradleProperty("mod_version").get()
val fabricLoaderVersion = sc.properties["deps.fabric_loader"]
val fabricApiVersion = sc.properties["deps.fabric_api"]

version = "$modVersion+$minecraftVersion"
base.archivesName.set("$modId-fabric")

sourceSets {
    main {
        // Version-specific code lives in src/versions/<minecraft version>/{shared,fabric}/java.
        java.setSrcDirs(listOf(
            rootProject.file("src/shared/java"),
            rootProject.file("src/fabric/java"),
            rootProject.file("src/versions/$minecraftVersion/shared/java"),
            rootProject.file("src/versions/$minecraftVersion/fabric/java")
        ))
        java.srcDir(layout.buildDirectory.dir("generated/sources/buildInfo/java"))
        resources.setSrcDirs(listOf(rootProject.file("src/main/resources")))
    }
}

val generatedBuildInfoDirectory = layout.buildDirectory.dir("generated/sources/buildInfo/java")
val generateBuildInfo = tasks.register("generateBuildInfo") {
    outputs.dir(generatedBuildInfoDirectory)

    doLast {
        val sourceFile = generatedBuildInfoDirectory.get()
            .file("io/github/odieusg/odiecraft/BuildInfo.java")
            .asFile
        sourceFile.parentFile.mkdirs()
        sourceFile.writeText(
            """
            package io.github.odieusg.odiecraft;

            public final class BuildInfo {
                public static final String MINECRAFT_VERSION = "$minecraftVersion";

                private BuildInfo() {
                }
            }
            """.trimIndent() + "\n"
        )
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    loomx.applyMojangMappings()

    modImplementation("net.fabricmc:fabric-loader:$fabricLoaderVersion")
    modImplementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    implementation(project(":core"))
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(generateBuildInfo)
}

tasks.withType<Jar>().configureEach {
    dependsOn(generateBuildInfo)
}

loom {
    runs {
        named("server") {
            runDirectory = fabricRunDirectory
        }
    }
}

java {
    withSourcesJar()
    sourceCompatibility = JavaVersion.toVersion(javaVersion)
    targetCompatibility = JavaVersion.toVersion(javaVersion)
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(javaVersion))
    }
}

tasks.processResources {
    exclude("META-INF/neoforge.mods.toml")

    val properties = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_version" to version.toString(),
        "minecraft_version" to minecraftVersion,
        "mc_min" to mcMin,
        "mc_max" to mcMax,
        "fabric_loader_version" to fabricLoaderVersion,
        "java_version" to javaVersion.toString()
    )
    inputs.properties(properties)
    filesMatching("fabric.mod.json") {
        expand(properties)
    }
}

tasks.named<Jar>("jar") {
    val coreShadowJar = project(":core").tasks.named<Jar>("shadowJar")
    dependsOn(coreShadowJar)
    from(coreShadowJar.map { zipTree(it.archiveFile.get().asFile) })
}
