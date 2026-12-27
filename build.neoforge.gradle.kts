plugins {
    id("net.neoforged.moddev") version "2.0.152"
}

evaluationDependsOn(":core")

val minecraftVersion = sc.current.version
val javaVersion = if (minecraftVersion == "1.21.1") 21 else 25
val modId = providers.gradleProperty("mod_id").get()
val modName = providers.gradleProperty("mod_name").get()
val modVersion = providers.gradleProperty("mod_version").get()
val neoForgeVersion = sc.properties["deps.neo_loader"]

version = "$modVersion+$minecraftVersion"
base.archivesName.set("$modId-neoforge")

sourceSets {
    main {
        // Version-specific code lives in src/versions/<minecraft version>/{shared,neoforge}/java.
        java.setSrcDirs(listOf(
            rootProject.file("src/shared/java"),
            rootProject.file("src/neoforge/java"),
            rootProject.file("src/versions/$minecraftVersion/shared/java"),
            rootProject.file("src/versions/$minecraftVersion/neoforge/java")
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
    implementation(project(":core"))
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(generateBuildInfo)
}

tasks.withType<Jar>().configureEach {
    dependsOn(generateBuildInfo)
}

neoForge {
    version = neoForgeVersion

    mods {
        register(modId) {
            sourceSet(sourceSets.main.get())
        }
    }

    runs {
        register("server") {
            gameDirectory = rootProject.file("run/neoforge/$minecraftVersion")
            server()
        }
    }
}

if (minecraftVersion == "1.21.1") {
    dependencies {
        add("additionalRuntimeClasspath", project(":core"))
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
    exclude("fabric.mod.json")

    val properties = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_version" to version.toString(),
        "minecraft_version" to minecraftVersion,
        "neoforge_version" to neoForgeVersion
    )
    inputs.properties(properties)
    filesMatching("META-INF/neoforge.mods.toml") {
        expand(properties)
    }
}

tasks.named<Jar>("jar") {
    val coreShadowJar = project(":core").tasks.named<Jar>("shadowJar")
    dependsOn(coreShadowJar)
    from(coreShadowJar.map { zipTree(it.archiveFile.get().asFile) })
}
