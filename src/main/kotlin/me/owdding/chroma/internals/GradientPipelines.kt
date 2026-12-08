package me.owdding.chroma.internals

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.CompareOp
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import me.owdding.chroma.MeowddingChroma.id
import me.owdding.chroma.gradient.PipelineResult
import me.owdding.chroma.gradient.util.GradientShader
import me.owdding.chroma.gradient.util.GradientShader.Companion.appendGradient
import net.minecraft.client.gui.Font
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.client.renderer.pipeline.variant.TextRenderPipelineVariant
import java.util.Optional

//? if 26.3
//import net.minecraft.client.renderer.oit.OitPipelineSet
//? if 26.2
//import com.mojang.renderpearl.api.pipeline.BindGroupLayout

private fun RenderPipeline.Builder.applyShaderParams(shader: GradientShader, displayMode: Font.DisplayMode?): RenderPipeline.Builder {
    return this.withLocation(id("gradient_text/${displayMode?.name?.lowercase()}${if (shader.grayscale) "_grayscale" else ""}"))
        .withVertexShader(id("text/gradient"))
        .withFragmentShader(id("text/gradient"))
        .apply {
            if (shader.grayscale) {
                withShaderDefine("IS_GRAYSCALE")
            }

            when (displayMode) {
                Font.DisplayMode.SEE_THROUGH -> {
                    withShaderDefine("IS_SEE_THROUGH")
                    withDepthStencilState(Optional.empty())
                }

                Font.DisplayMode.POLYGON_OFFSET -> {
                    withDepthStencilState(DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, 1.0F, 10.0F))
                }

                null -> {
                    withShaderDefine("IS_GUI")
                }

                else -> {}
            }
        }
        .appendGradient(shader)
}

internal object TextGradientPipelineUtils {

    //? if >= 26.4 {
    // TODO: memoizing isnt needed anymore I think
    internal val pipelineCreator0: (GradientShader, Font.DisplayMode?) -> PipelineResult = MemoizeUtil.memoize { shader, displayMode ->
        val location = id("gradient_text/${displayMode?.name?.lowercase()}${if (shader.grayscale) "_grayscale" else ""}")
        val builder = RenderPipeline.builder(
            when (displayMode) {
                NORMAL, Font.DisplayMode.POLYGON_OFFSET -> RenderPipelines.text(TextRenderPipelineVariant.WORLD, null)
                Font.DisplayMode.SEE_THROUGH -> RenderPipelines.TextParameters(TextRenderPipelineVariant.WORLD_SEE_THROUGH, null)
                null -> GuiPipeline.TEXT
            },
        ).applyShaderParams(shader, displayMode)


        if (displayMode == null || displayMode == Font.DisplayMode.SEE_THROUGH) { // see through and gui (displayMode = null) have no oit pass
            return@memoize RenderPipelines.register(builder.withColorTargetState(ColorTargetState(TRANSLUCENT)).build()) to null
        }

        val snippet = builder.buildSnippet()

        RenderPipelines.register(
            RenderPipeline.builder(snippet).withColorTargetState(ColorTargetState(TRANSLUCENT)).withLocation(location).build(),
        ) to RenderPipelines.register(OitPipelineSet.builder("meowdding/gradient_text_shader", builder).build())
    }
    //?} elif 26.3 {
    /*internal val pipelineCreator0: (GradientShader, Font.DisplayMode?) -> PipelineResult =
        MemoizeUtil.memoize { shader, displayMode ->
            val location = id("gradient_text/${displayMode?.name?.lowercase()}${if (shader.grayscale) "_grayscale" else ""}")
            val builder = RenderPipeline.builder(
                when (displayMode) {
                    NORMAL, POLYGON_OFFSET -> RenderPipelines.WORLD_TEXT_SNIPPET
                    SEE_THROUGH -> RenderPipelines.TEXT_SNIPPET
                    null -> RenderPipelines.GUI_TEXT_SNIPPET
                },
            ).applyShaderParams(shader, displayMode)


            if (displayMode == null || displayMode == SEE_THROUGH) { // see through and gui (displayMode = null) have no oit pass
                return@memoize RenderPipelines.register(builder.withColorTargetState(ColorTargetState(TRANSLUCENT)).build()) to null
            }

            val snippet = builder.buildSnippet()

            RenderPipelines.register(
                RenderPipeline.builder(snippet).withColorTargetState(ColorTargetState(TRANSLUCENT)).withLocation(location).build(),
            ) to RenderPipelines.register(OitPipelineSet.builder("meowdding/gradient_text_shader", builder).build())
        }
    *///?} elif 26.2 {
    /*internal val pipelineCreator0: (GradientShader, Font.DisplayMode?) -> PipelineResult = MemoizeUtil.memoize { shader, displayMode ->
        RenderPipelines.register(
            RenderPipeline.builder(
                *buildList {
                    when (displayMode) {
                        Font.DisplayMode.NORMAL, Font.DisplayMode.POLYGON_OFFSET -> add(RenderPipelines.WORLD_TEXT_SNIPPET)
                        Font.DisplayMode.SEE_THROUGH -> add(RenderPipelines.TEXT_SNIPPET)
                        null -> add(RenderPipelines.GUI_TEXT_SNIPPET)
                    }
                }.toTypedArray(),
            )
                .applyShaderParams(shader, displayMode)
                .withBindGroupLayout(BindGroupLayout.builder().build())
                .build(),
        )
    }
    *///? } elif 26.1 {
    /*internal val pipelineCreator0: (GradientShader, Font.DisplayMode?) -> PipelineResult = MemoizeUtil.memoize { shader, displayMode ->
        RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.TEXT_SNIPPET, RenderPipelines.FOG_SNIPPET)
                .withSampler("Sampler0")
                .withDepthStencilState(DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false, -1f, -10f))
                .applyShaderParams(shader, displayMode)
                .build(),
        )
    }
    *///?}
}
