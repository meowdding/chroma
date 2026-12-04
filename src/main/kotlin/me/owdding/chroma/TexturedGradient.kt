package me.owdding.chroma

import com.mojang.renderpearl.api.pipeline.RenderPipeline
import me.owdding.chroma.MeowddingChroma.id
import me.owdding.chroma.utils.MemoizeUtil
import me.owdding.chroma.utils.withShaderDefine
import me.owdding.chroma.utils.withUniform
import net.minecraft.client.renderer.RenderPipelines
import net.minecraft.util.ARGB
import org.joml.Vector4f

public object TexturedGradient {

    public fun guiTexturedGradient(gradient: GradientShader): RenderPipeline {
        return guiTexturedGradient(gradient.speed, gradient.direction, gradient.grayscale, gradient.provider)
    }

    public fun guiTexturedGradient(speed: Float = 1f, direction: GradientDirection = GradientDirection.RIGHT, colors: List<Int>): RenderPipeline {
        return guiTexturedGradient(speed, direction) { colors }
    }

    public fun guiTexturedGradient(
        speed: Float = 1f,
        direction: GradientDirection = GradientDirection.RIGHT,
        grayscale: Boolean = true,
        colors: GradientProvider,
    ): RenderPipeline = GUI_TEXTURED_GRADIENT(colors, speed, direction, grayscale)


    private val GUI_TEXTURED_GRADIENT = MemoizeUtil.memoize { colors: GradientProvider, speed: Float, direction: GradientDirection, grayscale: Boolean ->
        RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
                .withLocation(id("gui_textured_gradient"))
                .withFragmentShader(id("gui/tex_gradient"))
                .withShaderDefine(
                    "COLORS",
                    colors
                        .getColors()
                        .map { color -> Vector4f(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color)) }
                        .toTypedArray(),
                )
                .withShaderDefine("DIRECTION", direction.vec)
                .withShaderDefine("SPEED", speed)
                .withUniform("MeowddingChromaUniform")
                .apply {
                    if (grayscale) withShaderDefine("GRAYSCALE")
                }
                .build(),
        )
    }
}
