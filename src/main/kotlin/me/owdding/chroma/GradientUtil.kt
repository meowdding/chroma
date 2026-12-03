package me.owdding.chroma

import com.mojang.serialization.Codec
import me.owdding.chroma.generated.MeowddingChromaCodecs
import me.owdding.chroma.utils.MemoizeExtractor
import me.owdding.ktcodecs.GenerateCodec
import me.owdding.ktcodecs.IncludedCodec
import org.joml.Vector2f

/**
 * Storage for a basic Gradient
 *
 * @param provider A GradientProvider containing all colors
 * @param direction The direction of your gradient
 * @param speed How fast the gradient should be
 * @param grayscale If the original should be rendered in grayscale, doesn't do anything in GradientFill.
 *
 */
@GenerateCodec
public data class GradientShader(
    val provider: GradientProvider,
    val direction: GradientDirection = GradientDirection.RIGHT,
    val speed: Float = 1f,
    val grayscale: Boolean = false,
) {
    public constructor(
        colors: List<Int>,
        direction: GradientDirection = GradientDirection.RIGHT,
        speed: Float = 1f,
        grayscale: Boolean = false,
    ) : this({ colors }, direction, speed, grayscale)

    public constructor(
        vararg colors: Int,
        direction: GradientDirection = GradientDirection.RIGHT,
        speed: Float = 1f,
        grayscale: Boolean = false
    ) : this({ colors.toList() }, direction, speed, grayscale)

    // TODO: Replace gradienttextshader with this
    public fun asTextShader(): GradientTextShader = GradientTextShader(provider, direction, speed)

    public companion object {
        public val CODEC: Codec<GradientShader> = MeowddingChromaCodecs.getCodec<GradientShader>()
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
