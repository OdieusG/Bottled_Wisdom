plugins {
    `java-library`
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

val generatedSourceDirectory = layout.buildDirectory.dir("generated/sources/modMetadata/java")

sourceSets {
    main {
        java.srcDir(generatedSourceDirectory)
    }
}

val generateModMetadata = tasks.register("generateModMetadata") {
    val modId = providers.gradleProperty("mod_id")
    val modName = providers.gradleProperty("mod_name")

    inputs.property("mod_id", modId)
    inputs.property("mod_name", modName)
    outputs.dir(generatedSourceDirectory)

    doLast {
        val generatedSourceRoot = generatedSourceDirectory.get().asFile
        if (generatedSourceRoot.exists() && !generatedSourceRoot.deleteRecursively()) {
            throw GradleException("Could not clear generated core source directory: $generatedSourceRoot")
        }

        val sourceFile = generatedSourceDirectory.get()
            .file("io/github/odieusg/odiecraft/core/OdieCraft.java")
            .asFile
        sourceFile.parentFile.mkdirs()
        sourceFile.writeText(
            """
            package io.github.odieusg.odiecraft.core;

            public final class OdieCraft {
                public static final String MOD_ID = "${modId.get()}";
                public static final String MOD_NAME = "${modName.get()}";

                private OdieCraft() {
                }

                public static String loadMessage(String loader, String minecraftVersion) {
                    return MOD_NAME + " loaded (" + loader + " for Minecraft " + minecraftVersion + ")";
                }
            }
            """.trimIndent() + "\n"
        )
    }
}

tasks.named<JavaCompile>("compileJava") {
    dependsOn(generateModMetadata)
}
