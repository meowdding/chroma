package me.owdding.chroma.gradient.util

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.serialization.MapCodec
import me.owdding.chroma.MeowddingChroma.id
import me.owdding.chroma.generated.MeowddingChromaCodecs
import me.owdding.chroma.gradient.PipelineResult
import me.owdding.chroma.gradient.TextShader
import me.owdding.chroma.internals.TextGradientPipelineUtils
import me.owdding.chroma.internals.withShaderDefine
import me.owdding.chroma.internals.withUniform
import me.owdding.ktcodecs.FieldNames
import me.owdding.ktcodecs.GenerateCodec
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import org.joml.Vector4f

//? if < 26.4
//import net.minecraft.client.gui.Font

/**
 * Storage for a basic Gradient
 *
 * @param provider A GradientProvider containing all colors
 * @param direction The direction of your gradient
 * @param speed How fast the gradient should be
 * @param width The width of a specific color including its transition, lowest value is 0.0001f
 * @param grayscale If the original should be rendered in grayscale, doesn't do anything in GradientFill.
 *
 */
@GenerateCodec
public data class GradientShader(
    @FieldNames("provider", "providers", "colors") val provider: GradientProvider,
    val direction: GradientDirection = RIGHT,
    val speed: Float = 1f,
    val width: Float = 1f,
    val grayscale: Boolean = false,
) : TextShader {

    public constructor(
        colors: List<Int>,
        direction: GradientDirection = RIGHT,
        speed: Float = 1f,
        width: Float = 1f,
        grayscale: Boolean = false,
    ) : this({ colors }, direction, speed, width, grayscale)

    public constructor(
        vararg colors: Int,
        direction: GradientDirection = RIGHT,
        speed: Float = 1f,
        width: Float = 1f,
        grayscale: Boolean = false
    ) : this({ colors.toList() }, direction, speed, width, grayscale)


    public override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GradientShader) return false

        if (speed != other.speed) return false
        if (provider.getColors() != provider.getColors()) return false
        if (direction != other.direction) return false
        if (width != other.width) return false

        return true
    }

    override fun hashCode(): Int {
        var result = speed.hashCode()
        result = 31 * result + width.hashCode()
        result = 31 * result + grayscale.hashCode()
        result = 31 * result + provider.getColors().hashCode()
        result = 31 * result + direction.hashCode()
        return result
    }

    override val id: Identifier = ID
    override val codec: MapCodec<out TextShader> = CODEC

    //~ if >= 26.4 '(Font.DisplayMode?, Boolean) ->' -> '(RenderPipelines.TextParameters) ->', 'mode, _ ->' -> 'parameters ->', 'mode)' -> 'parameters)'
    override val pipeline: (RenderPipelines.TextParameters) -> PipelineResult = { parameters -> TextGradientPipelineUtils.pipelineCreator0(this, parameters) }

    override val useWhite: Boolean get() = true
    override val hasShadow: Boolean get() = true

    public companion object {
        public val CODEC: MapCodec<GradientShader> = MeowddingChromaCodecs.GradientShaderCodec
        public val ID: Identifier = id("gradient")

        internal fun RenderPipeline.Builder.appendGradient(shader: GradientShader): RenderPipeline.Builder = apply {
            withUniform("MeowddingChromaUniform")
            withShaderDefine(
                "COLORS",
                shader.provider.orWhite()
                    .getColors()
                    .map { color -> Vector4f(ARGB.redFloat(color), ARGB.greenFloat(color), ARGB.blueFloat(color), ARGB.alphaFloat(color)) }
                    .toTypedArray(),
            )
            withShaderDefine("DIRECTION", shader.direction.vec)
            withShaderDefine("SPEED", shader.speed)
            withShaderDefine("WIDTH", shader.width.coerceAtLeast(0.0001f))
        }
    }
}
