package me.owdding.chroma.internals

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.CompareOp
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import me.owdding.chroma.MeowddingChroma.id
import me.owdding.chroma.compat.iris.IrisCompatability
import me.owdding.chroma.gradient.PipelineResult
import me.owdding.chroma.gradient.util.GradientShader
import me.owdding.chroma.gradient.util.GradientShader.Companion.appendGradient
import net.minecraft.client.renderer.pipeline.RenderPipelines
import java.util.Optional

//? if >= 26.4 {
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import net.minecraft.client.renderer.BindGroupLayouts
//? }
//? if < 26.4
//import net.minecraft.client.gui.Font
//? if 26.3
//import net.minecraft.client.renderer.oit.OitPipelineSet
//? if 26.2
//import com.mojang.renderpearl.api.pipeline.BindGroupLayout

//~ if >= 26.4 ': Font.DisplayMode?' -> ': RenderPipelines.TextParameters'
private fun RenderPipeline.Builder.applyShaderParams(shader: GradientShader, parameters: RenderPipelines.TextParameters): RenderPipeline.Builder {
    val extra = buildString {
        if (shader.grayscale) append("_grayscale")

        //? if >= 26.4
        parameters.oitStage?.name?.lowercase()?.let { append("/$it") }
    }

    //~ if >= 26.4 '?.name?.lowercase()' -> '.variant.name', 'withLocation' -> 'withCustomLocation'
    return this.withCustomLocation(id("gradient_text/${parameters.variant.name}$extra"))
        .withVertexShader(id("text/gradient"))
        .withFragmentShader(id("text/gradient"))
        .apply {
            //? if < 26.4 {
            /*if (shader.grayscale) withShaderDefine("IS_GRAYSCALE")
            when (parameters) {
                Font.DisplayMode.SEE_THROUGH -> {
                    withShaderDefine("IS_SEE_THROUGH")
                    withDepthStencilState(Optional.empty())
                }

                Font.DisplayMode.POLYGON_OFFSET -> {
                    withDepthStencilState(DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, 1.0F, 10.0F))
                }

                null -> withShaderDefine("IS_GUI")
                else -> {}
            }*///?}
        }
        .appendGradient(shader)
}

internal object TextGradientPipelineUtils {

    //? if >= 26.4 {
    internal val pipelineCreator0: (GradientShader, RenderPipelines.TextParameters) -> PipelineResult = { shader, params ->
        RenderPipelines.dynamicPipeline(shader to params, "meowdding:gradient_text_pipeline") { (gradient, parameters) ->
            val builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withVertexShader("core/text")
                .withFragmentShader("core/text").
                withPrimitiveTopology(PrimitiveTopology.QUADS)

            if (parameters.variant.affectedByFogAndLight()) {
                builder.withBindGroupLayout(BindGroupLayouts.FOG)
                    .withBindGroupLayout(BindGroupLayouts.SAMPLER2)
                    .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_LIGHTMAP_COLOR)
                    .withShaderDefine("AFFECTED_BY_FOG_AND_LIGHT")
            } else {
                builder.withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            }

            if (parameters.variant.isGrayscale) {
                builder.withShaderDefine("IS_GRAYSCALE")
            }

            RenderPipelines.finishDynamicPipeline(builder, "text_" + parameters.variant.name().lowercase(), parameters.variant.supportsOit(), parameters.oitStage) { nonOitBuilder ->
                nonOitBuilder.withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
                if (parameters.variant.hasPolygonOffset()) {
                    nonOitBuilder.withDepthStencilState(DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, 1.0F, 10.0F))
                } else if (parameters.variant.affectedByFogAndLight()) {
                    nonOitBuilder.withDepthStencilState(DepthStencilState.DEFAULT)
                } else {
                    nonOitBuilder.withDepthStencilState(Optional.empty())
                }

                nonOitBuilder.applyShaderParams(gradient, parameters)
            }
        }.also {
            IrisCompatability.registerText(it)
        }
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
            ).also {
                IrisCompatability.registerText(it)
            } to RenderPipelines.register(OitPipelineSet.builder("meowdding/gradient_text_shader", builder).build()).also {
                IrisCompatability.registerText(it.accumulatePipeline)
                IrisCompatability.registerText(it.transmittancePipeline)
                IrisCompatability.registerText(it.depthBoundsPipeline)
            }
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
        ).also {
            IrisCompatability.registerText(it)
        }
    }
    *///? } elif 26.1 {
    /*internal val pipelineCreator0: (GradientShader, Font.DisplayMode?) -> PipelineResult = MemoizeUtil.memoize { shader, displayMode ->
        RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.TEXT_SNIPPET, RenderPipelines.FOG_SNIPPET)
                .withSampler("Sampler0")
                .withDepthStencilState(DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false, -1f, -10f))
                .applyShaderParams(shader, displayMode)
                .build(),
        ).also {
            IrisCompatability.registerText(it)
        }
    }
    *///?}
}
