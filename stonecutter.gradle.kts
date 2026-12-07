import dev.kikugie.stonecutter.build.config.ReplacementContainer
import org.gradle.api.publish.internal.component.DefaultAdhocSoftwareComponent
import org.gradle.kotlin.dsl.support.serviceOf

plugins {
    alias(libs.plugins.kotlin.symbol.processor) apply false
    `maven-publish`
}

stonecutter active "26.3"

stonecutter parameters {
    swaps["mod_version"] = "\"${project.version}\";"
    swaps["minecraft"] = "\"${current.version}\";"

    fun ReplacementContainer.StringReplacementSpec.rename(
        from: String,
        to: String,
        prefix: String? = null
    ) {
        val prefix = prefix?.plus(".") ?: ""
        replace("import $prefix$from;", "import $prefix$to;")
        replace("import $prefix$from as ${to.substringAfterLast('.')}", "import $prefix$to")
    }
    fun ReplacementContainer.StringReplacementSpec.move(
        from: String,
        to: String,
        prefix: String? = null
    ) {
        val prefix = prefix?.plus(".") ?: ""
        replace("$prefix$from".replace('/', '.'), "$prefix$to".replace('/', '.'))
        replace("$prefix$from".replace('.', '/'), "$prefix$to".replace('.', '/'))
    }

    class PackageMover(val fromPackage: String, val toPackage: String) {
        fun ReplacementContainer.StringReplacementSpec.moveRelative(vararg names: String) {
            names.forEach { name ->
                move("$fromPackage.$name", "$toPackage.$name")
            }
        }
        fun ReplacementContainer.StringReplacementSpec.move(vararg relatives: Pair<String, String>) {
            relatives.forEach { (old, new) ->
                move("$fromPackage.$old", "$toPackage.$new")
            }
        }
        fun ReplacementContainer.StringReplacementSpec.moveAndRename(vararg relatives: Pair<String, String>) {
            relatives.forEach { (old, new) ->
                rename("$fromPackage.$old", "$toPackage.$new")
            }
        }
    }

    fun movePackage(from: String, to: String, callback: PackageMover.() -> Unit) = PackageMover(from, to).callback()

    val minecraft = "net.minecraft"

    replacements {
        string(current.parsed >= "1.21.11") {
            replace("ResourceLocation", "Identifier")
        }

        string(current.parsed >= "26.1") {
            replace("classTweaker v2 named", "classTweaker v2 official")
        }

        string(current.parsed > "26.2") {
            val blaze3d = "com.mojang.blaze3d"
            val renderpearl = "com.mojang.renderpearl.api"

            rename("EnderMan", "Enderman", "$minecraft.world.entity.monster")
            rename("DynamicUniformStorage", "DynamicGpuDataStorage", "$minecraft.client.renderer")
            move("me.owdding.lib.platform.screens.*", "net.minecraft.client.input.*")

            move("me.owdding.lib.platform.screens.BaseParentWidget", "earth.terrarium.olympus.client.components.base.BaseParentWidget")

            movePackage(blaze3d, renderpearl) {
                moveRelative(
                    "GpuFormat",
                    "buffers.GpuBuffer",
                    "buffers.GpuBufferSlice",
                    "pipeline.BindGroupLayout",
                    "pipeline.BlendFunction",
                    "pipeline.ColorTargetState",
                    "pipeline.DepthStencilState",
                    "pipeline.RenderPipeline",
                    "textures.FilterMode",
                    "textures.GpuTexture",
                    "textures.GpuTextureView",
                    "vertex.VertexFormat",
                )
                move(
                    "systems.RenderPass" to "commands.RenderPass",
                    "systems.GpuDevice" to "device.GpuDevice",
                    "platform.CompareOp" to "pipeline.CompareOp",
                    "IndexType" to "pipeline.IndexType",
                    "PrimitiveTopology" to "pipeline.PrimitiveTopology",
                    "shaders.UniformType" to "pipeline.UniformType",
                )
            }

            rename("PipelineRenderer", "PipelineSubmit", "earth.terrarium.olympus.client.pipelines.renderer")
        }
    }
}

evaluationDependsOnChildren()

//<editor-fold desc="Breaking Changes Checker">
val versionProjects = stonecutter.versions.map { project(it.project) }
tasks.register<Exec>("checkBreakingChangesInternal") {
    group = "meowdding"
    description = "Compares the changes"
    versionProjects.forEach { project ->
        dependsOn(project.tasks.named("updateKotlinAbi"), project.tasks.named("copyApiData"))
        mustRunAfter(project.tasks.named("updateKotlinAbi"))
    }

    this.workingDir = rootProject.layout.projectDirectory.asFile
    this.setCommandLine("kotlin", ".github/scripts/compare_dumps.main.kts", "local")

    isIgnoreExitValue = true

    doFirst {
        standardOutputCapture.start()
    }
    doLast {
        standardOutputCapture.stop()
    }
}
val stoneProject = project

versionProjects.forEach { project ->
    project.tasks.named("resetApiData") {
        mustRunAfter(stoneProject.tasks.named("checkBreakingChangesInternal"))
    }
}

tasks.register("checkBreakingChanges") {
    group = "meowdding"
    description = "Checks for breaking changes"

    versionProjects.forEach { project ->
        dependsOn(project.tasks.named("updateKotlinAbi"), project.tasks.named("copyApiData"), project.tasks.named("resetApiData"))
    }
    dependsOn("checkBreakingChangesInternal")
}
//</editor-fold>

//<editor-fold desc="Publishing setup">

val componentFactory = project.serviceOf<SoftwareComponentFactory>()
val sbapiComponent = componentFactory.adhoc("sbapi")
val minecraftVersionAttribute = Attribute.of("net.minecraft.version", String::class.java)
val remappedAttribute = Attribute.of("net.fabricmc.remapped", String::class.java)

stonecutter.versions.forEach { (project, version) ->
    val gradleFriendlyVersion = version.replace(".", "")
    val project = project(project)

    // we don't want to publish the dummy version
    //if (project.isDummy()) return@forEach

    val java = project.components.getByName<DefaultAdhocSoftwareComponent>("java")
    java.usages.forEach { context ->
        val config = configurations.create(gradleFriendlyVersion + "_" + context.name) {
            isCanBeResolved = false
            isCanBeConsumed = true

            attributes.addAllLater(context.attributes)
            outgoing.artifacts.addAll(context.artifacts)
            dependencies.addAll( context.dependencies)
            dependencyConstraints.addAll(context.dependencyConstraints)


            outgoing.capability("me.owdding:chroma-$version:${rootProject.version}")
            outgoing.capability("me.owdding:chroma:${rootProject.version}")
        }
        sbapiComponent.addVariantsFromConfiguration(config) {
            mapToOptional()
        }
    }
}

publishing {
    publications {
        create("meowdding-chroma", MavenPublication::class.java) {
            artifactId = "chroma"
            from(sbapiComponent)
            pom {
                name.set("chroma")
                url.set("https://github.com/meowdding/chroma")

                scm {
                    connection.set("git:https://github.com/meowdding/chroma")
                    developerConnection.set("git:https://github.com/meowdding/chroma")
                    url.set("https://github.com/meowdding/chroma")
                }
            }
        }
    }
    repositories {
        maven {
            setUrl("https://maven.teamresourceful.com/repository/thatgravyboat/")
            credentials {
                username = System.getenv("MAVEN_USER") ?: providers.gradleProperty("maven_username").orNull
                password = System.getenv("MAVEN_PASS") ?: providers.gradleProperty("maven_password").orNull
            }
        }
    }
}
//</editor-fold>
