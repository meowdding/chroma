package me.owdding.chroma

import com.mojang.renderpearl.api.pipeline.RenderPipeline
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier
import net.minecraft.util.Util

//? >= 26.3
import net.minecraft.client.renderer.oit.OitPipelineSet

data class TextShaderInfo(val pipeline: PipelineResult, val texture: Identifier, val displayMode: Font.DisplayMode, val grayScale: Boolean)

val TEXT_RENDER_TYPE_CACHE: (TextShaderInfo) -> RenderType = Util.memoize<TextShaderInfo, RenderType> {
    RenderType.create(
        "meowddingchroma/font_shader",
        //~ if >= 26.3 'pipeline' -> 'pipeline.first'
        RenderSetup.builder(it.pipeline.first)
            //? if >= 26.3 {
            .apply {
                setOitPipelines(it.pipeline.second ?: return@apply)
            }
            //? }
            .useLightmap()
            .sortOnUpload()
            .withTexture("Sampler0", it.texture)
            .createRenderSetup(),
    )
}::apply

fun createTextRenderType(
    shader: TextShader,
    location: Identifier,
    mode: Font.DisplayMode,
    grayScale: Boolean,
): RenderType {
    return TEXT_RENDER_TYPE_CACHE(TextShaderInfo(shader.getPipelines(mode, grayScale), location, mode, grayScale))
}

//? if < 26.3 {
/*fun createTextRenderType(
    pipeline: RenderPipeline,
    location: Identifier,
    mode: Font.DisplayMode,
    grayScale: Boolean,
): RenderType {
    return TEXT_RENDER_TYPE_CACHE(TextShaderInfo(pipeline, location, mode, grayScale))
}
*///? }

fun Style.textShader(): TextShader? = this.`meowddingchroma$getTextShader`()

fun Style.withTextShader(shader: TextShader?): Style = this.`meowddingchroma$withTextShader`(shader) ?: this

fun MutableComponent.withTextShader(shader: TextShader?): MutableComponent = withStyle(style.withTextShader(shader))

var MutableComponent.textShader: TextShader?
    get() = this.style.textShader()
    set(value) {
        this.withStyle(style.withTextShader(value))
    }

//? if >= 26.3
typealias PipelineResult = Pair<RenderPipeline, OitPipelineSet?>
//? else
//typealias PipelineResult = RenderPipeline


interface TextShader {

    val id: Identifier

    val pipeline: (Font.DisplayMode?, Boolean) -> PipelineResult

    val useWhite: Boolean get() = true
    val hasShadow: Boolean? get() = null

    //? if < 26.3 {
    /*fun getPipeline(mode: Font.DisplayMode?, grayScale: Boolean): RenderPipeline = getPipelines(mode, grayScale)
    *///?}
    fun getPipelines(mode: Font.DisplayMode?, grayScale: Boolean): PipelineResult = pipeline(mode, grayScale)

    fun getRenderType(location: Identifier): RenderType = getRenderType(location, Font.DisplayMode.NORMAL, false)

    fun getRenderType(
        location: Identifier,
        mode: Font.DisplayMode,
        grayScale: Boolean,
    ): RenderType {
        return createTextRenderType(this, location, mode, grayScale)
    }
}
