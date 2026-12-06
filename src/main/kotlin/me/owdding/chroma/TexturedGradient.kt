package me.owdding.chroma

import com.mojang.renderpearl.api.pipeline.RenderPipeline
import me.owdding.chroma.GradientShader.Companion.appendGradient
import me.owdding.chroma.MeowddingChroma.id
import me.owdding.chroma.utils.MemoizeUtil
import net.minecraft.client.renderer.RenderPipelines

public object TexturedGradient {

    public fun guiTexturedGradient(
        colors: List<Int>,
        direction: GradientDirection = GradientDirection.RIGHT,
        speed: Float = 1f,
        width: Float = 1f,
        grayscale: Boolean = false,
    ): RenderPipeline = guiTexturedGradient(direction, speed, width, grayscale) { colors }

    public fun guiTexturedGradient(
        direction: GradientDirection = GradientDirection.RIGHT,
        speed: Float = 1f,
        width: Float = 1f,
        grayscale: Boolean = true,
        colors: GradientProvider,
    ): RenderPipeline = guiTexturedGradient(GradientShader(colors, direction, speed, width, grayscale))

    public fun guiTexturedGradient(gradient: GradientShader): RenderPipeline = GUI_TEXTURED_GRADIENT(gradient)

    private val GUI_TEXTURED_GRADIENT = MemoizeUtil.memoize { shader: GradientShader ->
        RenderPipelines.register(
            RenderPipeline.builder(RenderPipelines.GUI_TEXTURED_SNIPPET)
                .withLocation(id("gui_textured_gradient"))
                .withFragmentShader(id("gui/tex_gradient"))
                .appendGradient(shader)
                .apply {
                    if (shader.grayscale) withShaderDefine("GRAYSCALE")
                }
                .build(),
        )
    }
}
