plugins {
    java
    id("net.minecraftforge.gradle") version "7.0.42"
}

evaluationDependsOn(":core")

val minecraftVersion = sc.current.version
// Minecraft 1.21.x runs on Java 21; 26.1 and later need Java 25.
val javaVersion = if (minecraftVersion.startsWith("1.")) 21 else 25
val mcMin = sc.properties["mc.min"]
val mcMax = sc.properties["mc.max"]
val modId = providers.gradleProperty("mod_id").get()
val modName = providers.gradleProperty("mod_name").get()
val modVersion = providers.gradleProperty("mod_version").get()
val forgeVersion = sc.properties["deps.forge"]
// A node can borrow another version's Minecraft code (src.shared); Forge 1.21.5 uses 1.21.8's.
val sharedVersion = runCatching { sc.properties["src.shared"] }.getOrNull()?.toString() ?: minecraftVersion

// Jar names carry the Minecraft range the jar covers, e.g. bottledwisdom-forge-0.1.0+1.21.2-1.21.4.jar.
version = "$modVersion+" + (if (mcMin == mcMax) mcMin else "$mcMin-$mcMax")
base.archivesName.set("$modId-forge")

sourceSets {
    main {
        // Version-specific code lives in src/versions/<minecraft version>/{shared,forge}/java.
        java.setSrcDirs(listOf(
            rootProject.file("src/shared/java"),
            rootProject.file("src/forge/java"),
            rootProject.file("src/versions/$sharedVersion/shared/java"),
            rootProject.file("src/versions/$minecraftVersion/forge/java")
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

minecraft {
    // 1.21.x is obfuscated, so it builds against Mojang's official names; 26.1 and later ship unobfuscated.
    if (minecraftVersion.startsWith("1.")) {
        mappings("official", minecraftVersion)
    }
    runs {
        register("server") {
            workingDir.set(rootProject.layout.projectDirectory.dir("run/forge/$minecraftVersion"))
            args("--nogui")
        }
    }
}

repositories {
    minecraft.mavenizer(this)
    maven(fg.forgeMaven)
    maven(fg.minecraftLibsMaven)
    mavenCentral()
}

dependencies {
    implementation(minecraft.dependency("net.minecraftforge:forge:$minecraftVersion-$forgeVersion"))
    implementation(project(":core"))
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(generateBuildInfo)
}

tasks.withType<Jar>().configureEach {
    dependsOn(generateBuildInfo)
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
    exclude("fabric.mod.json", "META-INF/neoforge.mods.toml")

    val properties = mapOf(
        "mod_id" to modId,
        "mod_name" to modName,
        "mod_version" to version.toString(),
        "mc_range" to if (mcMin == mcMax) "[$mcMin]" else "[$mcMin,$mcMax]"
    )
    inputs.properties(properties)
    filesMatching("META-INF/mods.toml") {
        expand(properties)
    }
}

tasks.named<Jar>("jar") {
    val coreShadowJar = project(":core").tasks.named<Jar>("shadowJar")
    dependsOn(coreShadowJar)
    from(coreShadowJar.map { zipTree(it.archiveFile.get().asFile) })
    // Forge reads mixin configs from the jar manifest.
    manifest.attributes("MixinConfigs" to "$modId.mixins.json")
}

// Copies the finished jar into build/release at the root (run ./gradlew release).
tasks.register<Copy>("releaseJar") {
    dependsOn(":cleanRelease")
    from(tasks.named("jar"))
    into(rootProject.layout.buildDirectory.dir("release"))
}
