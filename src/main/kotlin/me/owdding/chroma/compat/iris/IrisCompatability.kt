package me.owdding.chroma.compat.iris

import com.mojang.blaze3d.pipeline.RenderPipeline
import net.fabricmc.loader.api.FabricLoader
import net.irisshaders.iris.api.v0.IrisApi
import net.irisshaders.iris.api.v0.IrisProgram
import net.irisshaders.iris.api.v0.IrisShadowProgram
import net.irisshaders.iris.pipeline.IrisPipelines
import net.irisshaders.iris.pipeline.programs.ShaderKey
import net.minecraft.resources.Identifier

internal interface IrisCompatability {
    fun registerText(renderPipeline: RenderPipeline) {}

    companion object : IrisCompatability by resolve() {
        init {
        }
    }
}
private object IrisCompatNoOp : IrisCompatability

private fun resolve(): IrisCompatability = if (FabricLoader.getInstance().isModLoaded("iris")) IrisCompatImpl else IrisCompatNoOp

private object IrisCompatImpl : IrisCompatability {
    val alreadyHandled: MutableSet<Identifier> = mutableSetOf()

    override fun registerText(renderPipeline: RenderPipeline) {
        if (alreadyHandled.contains(renderPipeline.location)) return
        alreadyHandled.add(renderPipeline.location)
        IrisPipelines.assignPipeline(renderPipeline, ShaderKey.TEXT)
        IrisPipelines.assignPipelineShadow(renderPipeline, ShaderKey.SHADOW_TEXT)
    }
}
