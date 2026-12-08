package me.owdding.chroma.gradient

import com.mojang.blaze3d.pipeline.RenderPipeline
import me.owdding.chroma.internals.MemoizeUtil
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier

//? if 26.3
//import net.minecraft.client.renderer.oit.OitPipelineSet

private val TEXT_RENDER_TYPE_CACHE: (PipelineResult, Identifier, Font.DisplayMode, Boolean) -> RenderType =
    MemoizeUtil.memoize<PipelineResult, Identifier, Font.DisplayMode, Boolean, RenderType> { pipeline, texture, _, _ ->
        RenderType.create(
            "meowddingchroma/font_shader",
            //? if >= 26.4
            RenderSetup.builder { stage -> if (stage == null) pipeline.first else pipeline.second }
            //? elif 26.3
            //RenderSetup.builder(pipeline.first)
            //? else
            //RenderSetup.builder(pipeline)
                //? if 26.3 {
                /*.apply {
                    setOitPipelines(pipeline.second ?: return@apply)
                }*/
                //? }
                //? if <= 26.1
                //.bufferSize(786432)
                .useLightmap()
                .sortOnUpload()
                .withTexture("Sampler0", texture)
                .createRenderSetup(),
        )
    }

@JvmName("createTextRenderType")
internal fun createTextRenderType(
    shader: TextShader,
    location: Identifier,
    mode: Font.DisplayMode,
    grayScale: Boolean,
): RenderType {
    return TEXT_RENDER_TYPE_CACHE(shader.getPipelines(mode, grayScale), location, mode, grayScale)
}

public fun Style.textShader(): TextShader? = this.`meowddingchroma$getTextShader`()

public fun Style.withTextShader(shader: TextShader?): Style = this.`meowddingchroma$withTextShader`(shader) ?: this

public fun MutableComponent.withTextShader(shader: TextShader?): MutableComponent = withStyle(style.withTextShader(shader))

public var MutableComponent.textShader: TextShader?
    get() = this.style.textShader()
    set(value) {
        this.withStyle(style.withTextShader(value))
    }

//? if >= 26.4
public typealias PipelineResult = Pair<RenderPipeline, Any>
//? elif 26.3
//public typealias PipelineResult = Pair<RenderPipeline, OitPipelineSet?>
//? else
//public typealias PipelineResult = RenderPipeline

public interface TextShader {

    public val id: Identifier

    public val pipeline: (Font.DisplayMode?, Boolean) -> PipelineResult

    public val useWhite: Boolean get() = true
    public val hasShadow: Boolean? get() = null

    //? if < 26.3 {
    /*public fun getPipeline(mode: Font.DisplayMode?, grayScale: Boolean): RenderPipeline = getPipelines(mode, grayScale)
    *///?}
    public fun getPipelines(mode: Font.DisplayMode?, grayScale: Boolean): PipelineResult = pipeline(mode, grayScale)

    public fun getRenderType(location: Identifier): RenderType = getRenderType(location, NORMAL, false)

    public fun getRenderType(
        location: Identifier,
        mode: Font.DisplayMode,
        grayScale: Boolean,
    ): RenderType = createTextRenderType(this, location, mode, grayScale)
}
