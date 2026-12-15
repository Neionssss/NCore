import groovy.json.JsonOutput
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream

plugins {
    id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT"
}

val modVersion="1.0.5"
val minecraftVersion="26.4"
val loomVersion="1.19-SNAPSHOT"
val modName= "ncore"
val loaderVersion = "0.20.1"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

repositories {
    maven("https://pkgs.dev.azure.com/djtheredstoner/DevAuth/_packaging/public/maven/v1")
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    implementation("net.fabricmc:fabric-loader:$loaderVersion")
    runtimeOnly("me.djtheredstoner:DevAuth-fabric:1.2.2")
}

tasks {
    val generatedResourcesDir = layout.buildDirectory.file("generated/resources").get().asFile
    val mixinFileName = "ncore.mixin.json"

    processResources {
        val mixinFiles = mutableListOf<String>()
        file("src/main/java/ncore/mixins").walkTopDown().filter { it.isFile && it.extension == "java" }.forEach { file ->
            val className = file.path.substringAfterLast("/").removeSuffix(".java")
            mixinFiles.add(className)
        }

        val mixinJson = mapOf("package" to "ncore.mixins", "client" to mixinFiles)
        val fabricJson = mapOf(
            "schemaVersion" to 1,
            "id" to modName,
            "version" to modVersion,
            "name" to modName,
            "authors" to listOf("Neion"),
            "environment" to "client",
            "entrypoints" to mapOf("client" to listOf("ncore.NCore")),
            "mixins" to listOf(mixinFileName),
            "depends" to mapOf(
                "fabricloader" to ">=${loaderVersion}",
                "minecraft" to minecraftVersion
            )
        )


        val outputFile = File(generatedResourcesDir, mixinFileName)
        val fabricFile = File(generatedResourcesDir, "fabric.mod.json")
        outputFile.parentFile.mkdirs()
        fabricFile.parentFile.mkdirs()
        outputFile.writeText(JsonOutput.toJson(mixinJson))
        fabricFile.writeText(JsonOutput.toJson(fabricJson))
        from(generatedResourcesDir)
        filteringCharset = "UTF-8"
    }

    withType<JavaCompile>().configureEach { options.encoding = "UTF-8" }

    jar {
        doLast {
            val jarFile = outputs.files.singleFile
            val tmpFile = jarFile.resolveSibling("${jarFile.name}.tmp")

            ZipFile(jarFile).use { zipIn ->
                ZipOutputStream(tmpFile.outputStream()).use { zipOut ->
                    zipIn.entries().toList().filterNot { entry -> entry.name.startsWith("META-INF/") }
                        .forEach { entry ->
                            zipOut.putNextEntry(entry)
                            zipIn.getInputStream(entry).copyTo(zipOut, 8192)
                        }
                }
            }
            jarFile.delete()
            tmpFile.renameTo(jarFile)
        }
    }
}
