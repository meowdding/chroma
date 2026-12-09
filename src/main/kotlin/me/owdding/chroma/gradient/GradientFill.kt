package me.owdding.chroma.gradient

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexConsumer
import me.owdding.chroma.MeowddingChroma.id
import me.owdding.chroma.gradient.util.GradientDirection
import me.owdding.chroma.gradient.util.GradientProvider
import me.owdding.chroma.gradient.util.GradientShader
import me.owdding.chroma.gradient.util.GradientShader.Companion.appendGradient
import me.owdding.chroma.internals.MemoizeUtil
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.navigation.ScreenPosition
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.TextureSetup
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.client.renderer.state.gui.GuiElementRenderState
import org.joml.Matrix3x2f
import com.mojang.blaze3d.systems.RenderSystem

//? if >= 26.4 {
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.pipeline.variant.GuiRenderPipelineVariant
import net.minecraft.client.renderer.BindGroupLayouts
//?}

public object GradientFill {

    public fun GuiGraphicsExtractor.animatedGradient(
        x: Int, y: Int,
        width: Int, height: Int,
        colors: List<Int>, direction: GradientDirection = RIGHT, speed: Float = 1f, chromaWidth: Float = 1f,
    ) {
        animatedGradient(x, y, width, height, GradientShader(colors, direction, speed, chromaWidth))
    }

    public fun GuiGraphicsExtractor.animatedGradient(
        x: Int, y: Int,
        width: Int, height: Int,
        direction: GradientDirection = RIGHT, speed: Float = 1f, gradientWidth: Float = 1f, colors: GradientProvider,
    ) {
        animatedGradient(x, y, width, height, GradientShader(colors, direction, speed, gradientWidth))
    }

    public fun GuiGraphicsExtractor.animatedGradient(x: Int, y: Int, width: Int, height: Int, gradient: GradientShader) {
        val pose = Matrix3x2f(this.pose())
        val scissor = this.scissorStack.peek()
        val pipeline = GUI_GRADIENT(gradient)
        val bounds = ScreenRectangle(ScreenPosition(x, y), width, height).transformAxisAligned(pose)

        // TODO: confirm this
        //? if 26.3
        //RenderSystem.getCompiledPipelineNullable(pipeline) ?: return // we skip, the compiling shouldn't take long

        this.guiRenderState.addGuiElement(
            object : GuiElementRenderState {
                override fun buildVertices(vertexConsumer: VertexConsumer) {
                    vertexConsumer.addVertexWith2DPose(pose, x.toFloat(), y.toFloat()).setColor(-1)
                    vertexConsumer.addVertexWith2DPose(pose, x.toFloat(), y.toFloat() + height).setColor(-1)
                    vertexConsumer.addVertexWith2DPose(pose, x.toFloat() + width, y.toFloat() + height).setColor(-1)
                    vertexConsumer.addVertexWith2DPose(pose, x.toFloat() + width, y.toFloat()).setColor(-1)
                }

                //~ if >= 26.4 'RenderPipeline' -> 'GuiPipeline'
                override fun pipeline(): GuiPipeline = pipeline
                override fun textureSetup(): TextureSetup = TextureSetup.noTexture()
                override fun scissorArea(): ScreenRectangle? = scissor
                override fun bounds(): ScreenRectangle = bounds
            },
        )
    }

    private val GUI_GRADIENT = MemoizeUtil.memoize { shader: GradientShader ->
        //? if >= 26.4
        GuiPipeline.of {
            //? if >= 26.4 {
            RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withColorTargetState(GuiRenderPipelineVariant.TEXTURED.colorTargetState)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withVertexShader("core/gui")
                .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            //?} else
            //RenderPipeline.builder(RenderPipelines.GUI_SNIPPET)
                .withLocation(id("gui_textured_gradient"))
                .withFragmentShader(id("gui/gradient"))
                .appendGradient(shader)
                .apply {
                    if (shader.grayscale) withShaderDefine("GRAYSCALE")
                }
                .build()
        //? if >= 26.4
        }
    }
}
