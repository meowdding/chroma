package me.owdding.chroma.gradient

import com.mojang.blaze3d.pipeline.RenderPipeline
import me.owdding.chroma.internals.MemoizeUtil
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier

//? if >= 26.4 {
import net.minecraft.client.gui.GuiPipeline
import net.minecraft.client.renderer.pipeline.variant.TextRenderPipelineVariant
//?}
//? if 26.3
//import net.minecraft.client.renderer.oit.OitPipelineSet

//? if >= 26.4 {
private val GUI_TEXT_RENDER_PIPELINE_CACHE: (Boolean, (RenderPipelines.TextParameters) -> PipelineResult) -> GuiPipeline =
    MemoizeUtil.memoize { grayscale, builder ->
        GuiPipeline.of {
            builder(RenderPipelines.TextParameters(if (!grayscale) TextRenderPipelineVariant.GUI else TextRenderPipelineVariant.GUI_GRAYSCALE, null))
        }
    }

private val TEXT_RENDER_TYPE_CACHE: (Identifier, Font.DisplayMode, Boolean, (RenderPipelines.TextParameters) -> PipelineResult) -> RenderType =
    { texture, mode, grayscale, builder ->

        val variant = when (mode) {
            NORMAL -> if (!grayscale) TextRenderPipelineVariant.WORLD else TextRenderPipelineVariant.WORLD_GRAYSCALE
            SEE_THROUGH -> if (!grayscale) TextRenderPipelineVariant.WORLD_SEE_THROUGH else TextRenderPipelineVariant.WORLD_GRAYSCALE_SEE_THROUGH
            POLYGON_OFFSET -> if (!grayscale) TextRenderPipelineVariant.WORLD_POLYGON_OFFSET else TextRenderPipelineVariant.WORLD_GRAYSCALE_POLYGON_OFFSET
        }

        val setup = if (variant.supportsOit) {
            RenderSetup.builder { stage ->
                builder(RenderPipelines.TextParameters(variant, stage))
            }
        } else {
            RenderSetup.nonOitBuilder(builder(RenderPipelines.TextParameters(variant, null)))
        }

        when (mode) {
            else -> {
                if (mode != NORMAL) setup.sortOnUpload()
                setup.withTexture("Sampler0", texture).useLightmap()
            }

        }

        RenderType.create("Meowdding Text Shader", setup.createRenderSetup())
    }
//?} else {
/*private val TEXT_RENDER_TYPE_CACHE: (Identifier, Font.DisplayMode, Boolean, PipelineResult) -> RenderType =
    MemoizeUtil.memoize<Identifier, Font.DisplayMode, Boolean, PipelineResult, RenderType> { texture, _, _, pipeline ->
        RenderType.create(
            "meowddingchroma/font_shader",
            //? if 26.3
            //RenderSetup.builder(pipeline.first)
            //? else
            RenderSetup.builder(pipeline)
                //? if 26.3 {
                /*.apply {
                    setOitPipelines(pipeline.second ?: return@apply)
                }
                *///? }
                //? if <= 26.1
                //.bufferSize(786432)
                .useLightmap()
                .sortOnUpload()
                .withTexture("Sampler0", texture)
                .createRenderSetup(),
        )
    }
*///? }

@JvmName("createTextRenderType")
internal fun createTextRenderType(
    shader: TextShader,
    location: Identifier,
    mode: Font.DisplayMode,
    grayScale: Boolean,
): RenderType {
    //~ if >= 26.4 'shader.getPipelines(mode, grayScale)' -> 'shader::getPipelines'
    return TEXT_RENDER_TYPE_CACHE(location, mode, grayScale, shader::getPipelines)
}

//? if >= 26.4 {
@JvmName("createTextGuiPipeline")
internal fun createTextGuiPipeline(
    shader: TextShader,
    grayScale: Boolean,
): GuiPipeline {
    return GUI_TEXT_RENDER_PIPELINE_CACHE(grayScale, shader::getPipelines)
}//?}

public fun Style.textShader(): TextShader? = this.`meowddingchroma$getTextShader`()

public fun Style.withTextShader(shader: TextShader?): Style = this.`meowddingchroma$withTextShader`(shader) ?: this

public fun MutableComponent.withTextShader(shader: TextShader?): MutableComponent = withStyle(style.withTextShader(shader))

public var MutableComponent.textShader: TextShader?
    get() = this.style.textShader()
    set(value) {
        this.withStyle(style.withTextShader(value))
    }

//? if >= 26.4
public typealias PipelineResult = RenderPipeline
//? elif 26.3
//public typealias PipelineResult = Pair<RenderPipeline, OitPipelineSet?>
//? else
//public typealias PipelineResult = RenderPipeline

public interface TextShader {

    public val id: Identifier

    //~ if >= 26.4 '(Font.DisplayMode?, Boolean)' -> '(RenderPipelines.TextParameters)'
    public val pipeline: (RenderPipelines.TextParameters) -> PipelineResult

    public val useWhite: Boolean get() = true
    public val hasShadow: Boolean? get() = null

    //? if < 26.3
    //public fun getPipeline(mode: Font.DisplayMode?, grayScale: Boolean): RenderPipeline = pipeline(mode, grayScale)
    //public fun getPipelines(mode: Font.DisplayMode?, grayScale: Boolean): PipelineResult = pipeline(mode, grayScale)
    //? elif < 26.4
    //public fun getPipelines(mode: Font.DisplayMode?, grayScale: Boolean): PipelineResult = pipeline(mode, grayScale)
    //? else
    public fun getPipelines(params: RenderPipelines.TextParameters): PipelineResult = pipeline(params)

    //? if >= 26.4
    public fun getGuiPipeline(): GuiPipeline = createTextGuiPipeline(this, false)

    public fun getRenderType(location: Identifier): RenderType = getRenderType(location, NORMAL, false)

    public fun getRenderType(
        location: Identifier,
        mode: Font.DisplayMode,
        grayScale: Boolean,
    ): RenderType = createTextRenderType(this, location, mode, grayScale)
}
