@file:OptIn(ExperimentalAbiValidation::class)

import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import java.nio.file.StandardCopyOption
import kotlin.io.path.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.copyTo
import kotlin.io.path.createParentDirectories
import kotlin.io.path.deleteIfExists
import kotlin.io.path.readBytes
import kotlin.io.path.writeBytes

plugins {
    id("dev.kikugie.loom-back-compat")
    kotlin("jvm")
    alias(libs.plugins.kotlin.symbol.processor)
    alias(libs.plugins.meowdding.auto.mixins)
    id("versioned-catalogues")
}

val archiveName = "Meowdding-Chroma"
base.archivesName = archiveName

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

sourceSets.register("testmod") {
    compileClasspath += sourceSets.main.get().compileClasspath
    runtimeClasspath += sourceSets.main.get().runtimeClasspath
}

loom {
    fabricModJsonPath = rootProject.file("src/main/resources/fabric.mod.json")
    accessWidenerPath = sc.process(
        rootProject.file("src/main/resources/meowdding-chroma.ct"),
        "build/processed.ct",
    )

    decompilerOptions.named("vineflower") {
        options.put("mark-corresponding-synthetics", "1")
    }

    runConfigs["client"].apply {
        preferGradleTask = true
        generateRunConfig = true
        jvmArguments.addAll("-Dfabric.modsFolder=${stonecutter.current.version.replace(".", "")}Mods")
    }

    runs {
        register("testmod") {
            client()
            preferGradleTask = true
            generateRunConfig = true
            runDirectory = rootProject.file("run")
            jvmArguments.addAll("-Dfabric.modsFolder=${stonecutter.current.version.replace(".", "")}Mods")

            sourceSet = "testmod"
        }
    }
}

repositories {
    fun scopedMaven(url: String, vararg paths: String) = exclusiveContent { forRepository { maven(url) }; filter { paths.forEach(::includeGroupAndSubgroups) } }
    mavenCentral()
    scopedMaven("https://maven.teamresourceful.com/repository/maven-public/", "me.owdding")
    scopedMaven("https://maven.nucleoid.xyz/", "eu.pb4")
}

dependencies {
    minecraft(versionedCatalog["minecraft"])
    loomx.applyMojangMappings()

    modImplementation(versionedCatalog["fabric-loader"])
    modImplementation(versionedCatalog["fabric-language-kotlin"])

    modImplementation(versionedCatalog["fabric-api"])

    compileOnly(versionedCatalog["placeholders"])
    compileOnly(versionedCatalog["iris"])

    compileOnly(versionedCatalog["meowdding.ktmodules"])
    compileOnly(versionedCatalog["meowdding.ktcodecs"])

    ksp(versionedCatalog["meowdding.ktmodules"])
    ksp(versionedCatalog["meowdding.ktcodecs"])

    "testmodImplementation"(sourceSets.main.get().output)
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

kotlin {
    explicitApi()
}

tasks {
    withType<ProcessResources>().configureEach {
        val mixinJava = "JAVA_${requiredJava.majorVersion}"
        filesMatching("*.mixins.json") { expand("java" to mixinJava) }
    }

    processResources {
        val props = mapOf(
            "version" to project.version,
            "minecraft" to versionedCatalog.version("minecraft-range"),
            "fl" to versionedCatalog.version("fabric-loader"),
            "flk" to versionedCatalog.version("fabric-language-kotlin"),
        )
        inputs.properties(props)

        filesMatching("fabric.mod.json") { expand(props) }
    }
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        optIn.addAll(
            "kotlin.time.ExperimentalTime",
            "kotlin.ExperimentalVersionOverloading",
            "kotlin.contracts.ExperimentalContracts",
        )
        freeCompilerArgs.addAll(
            "-Xbackend-threads=1",
            "-Xcontext-sensitive-resolution",
            "-Xnullability-annotations=@org.jspecify.annotations:ignore",
            "-Xwarning-level=DEPRECATION:disabled",
            "-Xwarning-level=REDUNDANT_VISIBILITY_MODIFIER:disabled",
        )
        allWarningsAsErrors = true
        extraWarnings = true
    }
}

ksp {
    arg("meowdding.project_name", "MeowddingChroma")
    arg("meowdding.package", "me.owdding.chroma.generated")
}

autoMixins {
    mixinPackage = "me.owdding.chroma.mixin"
    projectName = "meowdding-chroma"
}

tasks.named<Jar>("jar") {
    archiveClassifier.set("${stonecutter.current.version}-main")
    archiveFileName.set("${archiveName}-${project.version}+${stonecutter.current.version}.jar")
}

tasks.named<Jar>("sourcesJar") {
    archiveClassifier.set("${stonecutter.current.version}-sources")
    archiveFileName.set("${archiveName}-${project.version}+${stonecutter.current.version}-sources.jar")
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}

tasks.withType<Jar> {
    archiveBaseName = archiveName
}


tasks.named("build") {
    val files = tasks.named("jar").map { it.outputs.files }
    inputs.properties(
        "project_name" to project.name,
        "project_dir" to rootProject.projectDir.toPath().absolutePathString(),
        "mc_version" to stonecutter.current.version,
        "version" to project.version.toString(),
        "archive_name" to archiveName
    )

    doLast {
        val from = files.get().files.first().toPath()
        val projectDir = this.inputs.properties["project_dir"].toString()
        val version = this.inputs.properties["version"]
        val mcVersion = this.inputs.properties["mc_version"]
        val archiveName = this.inputs.properties["archive_name"]

        val targetFile = Path(projectDir).resolve("build/libs/${archiveName}-$version+${mcVersion}.jar")
        targetFile.createParentDirectories()
        targetFile.writeBytes(from.readBytes())
    }
}


// API/ABI checks

kotlin {
    abiValidation {
        filters {
            exclude {
                byNames.addAll(
                    "me.owdding.chroma.mixins.**"
                )
            }
        }
    }
}

tasks.named("checkKotlinAbi") { enabled = false }

tasks.named("updateKotlinAbi") {
    mustRunAfter("copyApiData")
}

tasks.register("copyApiData") {
    group = "meowdding"
    description = "Copy old files"

    val name = project.name

    doFirst {
        val path = layout.projectDirectory.asFile.toPath()
        val api = path.resolve("api/${name}.api")
        api.copyTo(api.resolveSibling("${name}.api.old"), StandardCopyOption.REPLACE_EXISTING)
    }
}


tasks.register("resetApiData") {
    group = "meowdding"
    description = "Rever api data to before update"

    val name = project.name

    doFirst {
        val path = layout.projectDirectory.asFile.toPath()
        val api = path.resolve("api/${name}.api")
        val backupApi = api.resolveSibling("${name}.api.old")
        backupApi.copyTo(api, StandardCopyOption.REPLACE_EXISTING)
        backupApi.deleteIfExists()
    }
}
