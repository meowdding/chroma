package me.owdding.chroma

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import me.owdding.chroma.gradient.PrideShader
import me.owdding.chroma.gradient.TextShader
import me.owdding.chroma.gradient.util.GradientShader
import me.owdding.chroma.internals.CustomComponentCodec
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier
import net.minecraft.util.ExtraCodecs

public const val ENTRYPOINT: String = "me.owdding.chroma.codecs"

public interface ChromaCodecEntrypoint {
    public fun registerTextShaderCodecs(idMapper: ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<out TextShader>>)
}

public object ChromaCodecs : ChromaCodecEntrypoint {
    private val textCodecMapper: ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<out TextShader>> = ExtraCodecs.LateBoundIdMapper()
    public val TEXT_SHADER_CODEC: Codec<TextShader> = textCodecMapper.codec(Identifier.CODEC).dispatch({ it.codec }) { it }
    public val STYLE_WITH_SHADER_CODEC: Codec<Style> = CustomComponentCodec.STYLE_WITH_SHADER_CODEC.codec()
    public val COMPONENT_WITH_SHADER_CODEC: Codec<Component> = CustomComponentCodec.CUSTOM_COMPONENT_CODEC

    public fun init() {
        val entries = FabricLoader.getInstance().getEntrypoints(ENTRYPOINT, ChromaCodecEntrypoint::class.java)
        entries.forEach {
            it.registerTextShaderCodecs(textCodecMapper)
        }
    }

    override fun registerTextShaderCodecs(idMapper: ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<out TextShader>>) {
        idMapper.put(GradientShader.ID, GradientShader.CODEC)
        idMapper.put(PrideShader.ID, PrideShader.CODEC)

        // these can only ever be serialized from
        idMapper.put(Identifier.fromNamespaceAndPath("meowdding-lib", "gradient"), MapCodec.recursive<GradientShader>("fake_gradient") { GradientShader.CODEC })
        idMapper.put(Identifier.fromNamespaceAndPath("meowdding-lib", "named_gradient"), MapCodec.recursive<PrideShader>("fake_named_gradient") { PrideShader.CODEC })
    }
}
