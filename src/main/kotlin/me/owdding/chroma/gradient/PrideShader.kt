package me.owdding.chroma.gradient

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import me.owdding.chroma.MeowddingChroma.id
import me.owdding.chroma.generated.MeowddingChromaCodecs
import me.owdding.chroma.gradient.util.GradientDirection
import me.owdding.chroma.gradient.util.GradientProvider
import me.owdding.chroma.gradient.util.GradientShader
import net.minecraft.resources.Identifier

private val PRIDE_ID: Identifier = id("named_gradient")
private val PRIDE_CODEC: MapCodec<PrideShader> = Codec.lazyInitialized {
    MeowddingChromaCodecs.getCodec<PrideShader>()
}.fieldOf("name")

public enum class PrideShader(colors: List<Int>, private val shader: GradientShader = GradientShader(colors)) : TextShader by shader, GradientProvider by shader.provider {
    RAINBOW(0xFF0000, 0xFF7F00, 0xFFFF00, 0x00FF00, 0x0000FF, 0x4B0082, 0x8B00FF),
    BISEXUAL(0xD60270, 0x9B4F96, 0x0038A8),
    GAY(0x078D70, 0x26CEAA, 0x98E8C1, 0xFFFFFF, 0x7BADE2, 0x5049CC, 0x3D1A78),
    LESBIAN(0xD62900, 0xFF9A56, 0xFFAC54, 0xFFFFFF, 0xD362A4, 0xB9558A, 0xA40061),
    PANSEXUAL(0xFF1B8D, 0xFFD800, 0x1BB3FF),
    ASEXUAL(0x000000, 0xA4A4A4, 0xFFFFFF, 0x810081),
    NON_BINARY(0xFFD800, 0xFFFFFF, 0x9C59D1, 0x000000),
    TRANS(0x55CDFC, 0xF7A8B8, 0xFFFFFF, 0xF7A8B8, 0x55CDFC),
    GENDERFLUID(0xFF76A4, 0xFFFFFF, 0xC011D7, 0x000000, 0x2F3CBE),
    AROMANTIC(0x3AA640, 0xA8D47A, 0xFFFFFF, 0xAAABAB, 0x000000),
    AROACE(0xE28C00, 0xECCD00, 0xFFFFFF, 0x62AEDC, 0x203856)
    ;

    override val id: Identifier = PRIDE_ID
    override val codec: MapCodec<out TextShader> = PRIDE_CODEC

    constructor(vararg colors: Int) : this(colors.toList())

    public fun shader(): GradientShader = shader
    public fun withParams(direction: GradientDirection = RIGHT, speed: Float = 1f, width: Float = 1f): GradientShader {
        return GradientShader(getColors(), direction, speed = speed, width = width)
    }

    public companion object {
        public val ID: Identifier = PRIDE_ID
        public val CODEC: MapCodec<PrideShader> = PRIDE_CODEC
    }
}
