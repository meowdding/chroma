package me.owdding.chroma.gradient

import com.mojang.blaze3d.pipeline.RenderPipeline
import me.owdding.chroma.MeowddingChroma.id
import me.owdding.chroma.gradient.util.GradientDirection
import me.owdding.chroma.gradient.util.GradientProvider
import me.owdding.chroma.gradient.util.GradientShader
import me.owdding.chroma.gradient.util.GradientShader.Companion.appendGradient
import me.owdding.chroma.internals.MemoizeUtil
import net.minecraft.client.renderer.pipeline.RenderPipelines

//? if >= 26.4
import net.minecraft.client.gui.GuiPipeline

public object TexturedGradient {

    public fun guiTexturedGradient(
        colors: List<Int>,
        direction: GradientDirection = RIGHT,
        speed: Float = 1f,
        width: Float = 1f,
        grayscale: Boolean = false,
        //~ if >= 26.4 'RenderPipeline' -> 'GuiPipeline'
    ): GuiPipeline = guiTexturedGradient(direction, speed, width, grayscale) { colors }

    public fun guiTexturedGradient(
        direction: GradientDirection = RIGHT,
        speed: Float = 1f,
        width: Float = 1f,
        grayscale: Boolean = true,
        colors: GradientProvider,
        //~ if >= 26.4 'RenderPipeline' -> 'GuiPipeline'
    ): GuiPipeline = guiTexturedGradient(GradientShader(colors, direction, speed, width, grayscale))

    //~ if >= 26.4 'RenderPipeline' -> 'GuiPipeline'
    public fun guiTexturedGradient(gradient: GradientShader): GuiPipeline = GUI_TEXTURED_GRADIENT(gradient)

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
