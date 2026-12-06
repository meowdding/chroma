package me.owdding.chroma.gradient.util

import com.mojang.serialization.Codec
import me.owdding.chroma.internals.MemoizeExtractor
import me.owdding.ktcodecs.IncludedCodec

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
