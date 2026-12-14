package me.owdding.chroma.gradient

import net.minecraft.client.gui.GuiGraphicsExtractor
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
}
