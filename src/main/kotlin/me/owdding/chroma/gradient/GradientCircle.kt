package me.owdding.chroma.gradient

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.VertexConsumer
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import me.owdding.chroma.MeowddingChroma
import me.owdding.chroma.gradient.util.GradientDirection
import me.owdding.chroma.gradient.util.GradientShader
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.TextureSetup
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.client.renderer.state.gui.GuiElementRenderState
import net.minecraft.util.ARGB
import net.minecraft.util.Mth
import org.joml.Matrix3x2f
import org.joml.Matrix3x2fc
import kotlin.math.floor

//? if >= 26.4 {
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.BindGroupLayouts
//? }

//? if > 26.1
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
//? else {
/*import com.mojang.blaze3d.vertex.VertexFormat
*///? }

public object GradientCircle {


    public fun GuiGraphicsExtractor.gradientCircle(
        centerX: Int, centerY: Int,
        radius: Int,
        colors: List<Int>,
        direction: GradientDirection = RIGHT,
        speed: Float = 1f,
        chromaWidth: Float = 1f,
    ) {
        gradientCircle(centerX, centerY, radius, GradientShader(colors, direction, speed, chromaWidth))
    }

    public fun GuiGraphicsExtractor.gradientCircle(
        centerX: Int, centerY: Int,
        radius: Int,
        gradient: GradientShader,
    ) {
        guiRenderState.addGuiElement(
            GradientCircleGuiElement(
                centerX, centerY, radius,
                scissorStack.peek(), gradient, Matrix3x2f(pose()),
            ),
        )
    }

    //~ if >= 26.4 'GUI_SNIPPET' -> 'GLOBALS_SNIPPET'
    private val pipeline = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        //? if >= 26.4 {
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withVertexShader("core/gui")
        .withFragmentShader("core/gui")
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
        //? }
        //? if > 26.1
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
        //? else *explenation for quads below in the vertex code*
        //.withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
        .withLocation(MeowddingChroma.id("gradient_triangles"))
        .build()

    //? if >= 26.4
    private val guiPipeline = GuiPipeline.of { pipeline }

    private data class GradientCircleGuiElement(
        val bounds: ScreenRectangle,
        val scissor: ScreenRectangle?,
        val gradient: GradientShader,
        val pose: Matrix3x2fc,
    ) : GuiElementRenderState {
        constructor(
            centerX: Int, centerY: Int, radius: Int,
            scissor: ScreenRectangle?,
            gradient: GradientShader,
            pose: Matrix3x2fc,
        ) : this(
            ScreenRectangle(centerX - radius, centerY - radius, radius * 2, radius * 2),
            scissor, gradient, pose,
        )

        override fun buildVertices(vertexConsumer: VertexConsumer) {
            val radius = bounds.width / 2
            val centerX = bounds.left() + radius.toFloat()
            val centerY = bounds.top() + radius.toFloat()

            val colors = gradient.provider.getColors()
            val colorAmount = colors.size

            // we treat speed of 1 as 1 revolution / 5 s
            val rotation = ((System.currentTimeMillis() % 5000) / 5000f) * gradient.speed * Math.PI * 2
            val circumference = (Math.PI * 2 * radius * 5).toInt() // this is basically the resolution of our circle
            (0..<circumference).forEach {
                val progress = (it / circumference.toDouble())
                val nextProgress = ((it + 1) / circumference.toDouble())
                val angle = progress * (Math.PI * 2) + rotation
                val nextAngle = nextProgress * (Math.PI * 2) + rotation

                val color = ARGB.opaque(colors[floor(progress * colorAmount).toInt().coerceIn(0, colorAmount)])

                vertexConsumer.addVertexWith2DPose(pose, centerX, centerY).setColor(color)
                vertexConsumer.addVertexWith2DPose(
                    pose,
                    centerX + Mth.cos(nextAngle) * radius,
                    centerY + Mth.sin(nextAngle) * radius,
                ).setColor(color)
                vertexConsumer.addVertexWith2DPose(
                    pose,
                    centerX + Mth.cos(angle) * radius,
                    centerY + Mth.sin(angle) * radius,
                ).setColor(color)
                //? if 26.1 *for some reason if we use any of the triangle vertex formats the rendering breaks*
                //vertexConsumer.addVertexWith2DPose(pose, centerX, centerY).setColor(color)
            }

        }

        //? if >= 26.4
        override fun pipeline(): GuiPipeline = guiPipeline
        //? else
        //override fun pipeline(): RenderPipeline = pipeline
        override fun textureSetup(): TextureSetup = TextureSetup.noTexture()
        override fun scissorArea(): ScreenRectangle? = scissor
        override fun bounds(): ScreenRectangle = bounds
    }
}
