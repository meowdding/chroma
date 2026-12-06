package me.owdding.chroma

import com.mojang.renderpearl.api.pipeline.RenderPipeline
import com.mojang.serialization.Codec
import me.owdding.chroma.MeowddingChroma.id
import me.owdding.chroma.generated.MeowddingChromaCodecs
import me.owdding.chroma.internals.TextGradientPipelineUtils
import me.owdding.chroma.utils.MemoizeExtractor
import me.owdding.chroma.utils.withShaderDefine
import me.owdding.chroma.utils.withUniform
import me.owdding.ktcodecs.GenerateCodec
import me.owdding.ktcodecs.IncludedCodec
import net.minecraft.client.gui.Font
import net.minecraft.resources.Identifier
import net.minecraft.util.ARGB
import org.joml.Vector2f
import org.joml.Vector4f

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
    val provider: GradientProvider,
    val direction: GradientDirection = GradientDirection.RIGHT,
    val speed: Float = 1f,
    val width: Float = 1f,
    val grayscale: Boolean = false,
) : TextShader {
    public constructor(
        colors: List<Int>,
        direction: GradientDirection = GradientDirection.RIGHT,
        speed: Float = 1f,
        width: Float = 1f,
        grayscale: Boolean = false,
    ) : this({ colors }, direction, speed, width, grayscale)

    public constructor(
        vararg colors: Int,
        direction: GradientDirection = GradientDirection.RIGHT,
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

    override val id: Identifier = id("gradient")
    override val pipeline: (Font.DisplayMode?, Boolean) -> PipelineResult = { mode, _ -> TextGradientPipelineUtils.pipelineCreator0(this, mode) }

    override val useWhite: Boolean get() = true
    override val hasShadow: Boolean get() = true

    public companion object {
        public val CODEC: Codec<GradientShader> = MeowddingChromaCodecs.getCodec<GradientShader>()

        internal fun RenderPipeline.Builder.appendGradient(shader: GradientShader): RenderPipeline.Builder = apply {
            withUniform("MeowddingChromaUniform")
            withShaderDefine(
                "COLORS",
                shader.provider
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

public fun interface GradientProvider : MemoizeExtractor {
    public fun getColors(): List<Int>

    public companion object {
        @IncludedCodec
        public val CODEC: Codec<GradientProvider> = Codec.INT.listOf(1, MAX_VALUE).xmap(
            { GradientProvider { it } },
            { it.getColors() },
        )
    }

    override fun cacheType(): Any? = getColors()
}

public enum class GradientDirection(public val vec: Vector2f) {
    LEFT(Vector2f(1f, 0f)),
    RIGHT(Vector2f(-1f, 0f)),
    UP(Vector2f(0f, -1f)),
    DOWN(Vector2f(0f, 1f)),
    DOWN_LEFT(Vector2f(1f, 1f)),
    DOWN_RIGHT(Vector2f(-1f, 1f)),
    UP_LEFT(Vector2f(1f, -1f)),
    UP_RIGHT(Vector2f(-1f, -1f)),
    ;

    private val formattedName = name.lowercase().split("_").joinToString(" ") { it.replaceFirstChar { it.uppercase() } }
    public override fun toString(): String = formattedName
}
