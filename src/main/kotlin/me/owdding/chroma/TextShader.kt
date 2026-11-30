package me.owdding.chroma

import com.mojang.renderpearl.api.pipeline.RenderPipeline
import me.owdding.chroma.utils.MemoizeUtil
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier

//? >= 26.3
import net.minecraft.client.renderer.oit.OitPipelineSet

private val TEXT_RENDER_TYPE_CACHE: (PipelineResult, Identifier, Font.DisplayMode, Boolean) -> RenderType =
    MemoizeUtil.memoize<PipelineResult, Identifier, Font.DisplayMode, Boolean, RenderType> { pipeline, texture, _, _ ->
        RenderType.create(
            "meowddingchroma/font_shader",
            //~ if >= 26.3 'pipeline' -> 'pipeline.first'
            RenderSetup.builder(pipeline.first)
                //? if >= 26.3 {
                .apply {
                    setOitPipelines(pipeline.second ?: return@apply)
                }
                //? }
                .useLightmap()
                .sortOnUpload()
                .withTexture("Sampler0", texture)
                .createRenderSetup(),
        )
    }

fun createTextRenderType(
    shader: TextShader,
    location: Identifier,
    mode: Font.DisplayMode,
    grayScale: Boolean,
): RenderType {
    return TEXT_RENDER_TYPE_CACHE(shader.getPipelines(mode, grayScale), location, mode, grayScale)
}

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
