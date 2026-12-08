package me.owdding.chroma.gradient

import com.mojang.serialization.Codec
import com.mojang.serialization.MapCodec
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.resources.Identifier
import org.jetbrains.annotations.ApiStatus

public object TextShaders {

    public var activeShader: TextShader? = null
        @JvmStatic get
        @JvmStatic @ApiStatus.Internal set

    @JvmStatic
    internal fun pushShader(shader: TextShader?) = activeShader.apply {
        activeShader = shader
    }

    public fun GuiGraphicsExtractor.withTextShader(shader: TextShader?, action: () -> Unit): Unit = pushPop(shader, action)

    public fun pushPop(shader: TextShader?, action: () -> Unit) {
        activeShader = shader
        action()
        activeShader = null
    }

    private val codecRegistry by lazy {
        val registry = mutableMapOf<Identifier, MapCodec<out TextShader>>()
        //RegisterTextShaderEvent(registry).post(SkyBlockAPI.eventBus)
        registry
    }

    public val CODEC: Codec<TextShader> = Identifier.CODEC.dispatch({ it.id }, { codecRegistry[it]!! })

    /*@Subscription
    private fun register(event: RegisterTextShaderEvent) {
        event.register(GradientTextShader.ID, GradientTextShader.CODEC)

        Text.of {
            this.textShader = PrideShader.BISEXUAL
        }
    }*/
}
