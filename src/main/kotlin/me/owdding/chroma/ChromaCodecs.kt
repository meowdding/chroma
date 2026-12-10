package me.owdding.chroma

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import me.owdding.chroma.gradient.PrideShader
import me.owdding.chroma.gradient.TextShader
import me.owdding.chroma.gradient.util.GradientShader
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.resources.Identifier
import net.minecraft.util.ExtraCodecs

public const val ENTRYPOINT: String = "me.owdding.chroma.codecs"

public interface ChromaCodecEntrypoint {
    public fun registerTextShaderCodecs(idMapper: ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<out TextShader>>)
}

public object ChromaCodecs : ChromaCodecEntrypoint {

    private val textCodecMapper: ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<out TextShader>> = ExtraCodecs.LateBoundIdMapper()
    public val TEXT_SHADER_CODEC: Codec<out TextShader> = textCodecMapper.codec(Identifier.CODEC).dispatch({ it.codec }) { it }

    public fun init() {
        val entries = FabricLoader.getInstance().getEntrypoints(ENTRYPOINT, ChromaCodecEntrypoint::class.java)
        entries.forEach {
            it.registerTextShaderCodecs(textCodecMapper)
        }
    }

    override fun registerTextShaderCodecs(idMapper: ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<out TextShader>>) {
        idMapper.put(GradientShader.ID, GradientShader.CODEC)
        idMapper.put(PrideShader.ID, PrideShader.CODEC)
    }
}
