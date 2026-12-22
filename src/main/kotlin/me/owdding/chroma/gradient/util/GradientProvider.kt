package me.owdding.chroma.gradient.util

import com.mojang.serialization.Codec
import me.owdding.chroma.internals.MemoizeExtractor
import me.owdding.ktcodecs.IncludedCodec

public fun interface GradientProvider : MemoizeExtractor {
    public fun getColors(): List<Int>

    public companion object {
        @IncludedCodec
        public val CODEC: Codec<GradientProvider> = Codec.INT.listOf().xmap(
            { GradientProvider { it } },
            { it.getColors() },
        )

        private val WHITE: GradientProvider = { listOf(-1) }
    }

    public fun orWhite(): GradientProvider = this.takeIf { getColors().isNotEmpty() } ?: WHITE

    override fun cacheType(): Any? = getColors()
}
