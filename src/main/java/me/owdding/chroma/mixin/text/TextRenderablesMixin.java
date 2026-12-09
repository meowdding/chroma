package me.owdding.chroma.mixin.text;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import me.owdding.chroma.accessor.FontPipelineHolder;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

//? if >= 26.4
import me.owdding.chroma.gradient.TextShaders;
//~ if >= 26.4 'RenderPipeline' -> 'GuiPipeline'
import com.mojang.blaze3d.pipeline.RenderPipeline;

@Mixin(targets = {
    "net.minecraft.client.gui.font.glyphs.BakedSheetGlyph$GlyphInstance",
    "net.minecraft.client.gui.font.glyphs.BakedSheetGlyph$EffectInstance",
})
public abstract class TextRenderablesMixin {

    @WrapMethod(method = "guiPipeline")
        //~ if >=26.4 'RenderPipeline' -> 'GuiPipeline'
    private GuiPipeline meowddingchroma$usePipeline(Operation<GuiPipeline> original) {
        var holder = FontPipelineHolder.getHolder(this);
        //? if >=26.4 {
        var pipeline = holder != null ? holder.meowddingchroma$getPipeline() : TextShaders.getActiveShader();
        var shader = TextShaders.pushShader$me_owdding_Meowdding_Chroma(pipeline);
        var result = original.call();
        TextShaders.setActiveShader(shader);
        return result;
        //?} else {
        /*var pipeline = holder != null ? holder.meowddingchroma$getPipeline() : null;
        if (pipeline == null) {
            return original.call();
        }
        //~ if >=26.3 ');' -> ').getFirst();'
        return pipeline.getPipelines(null, false).getFirst();
        *///?}
    }

    @SuppressWarnings("ConstantValue")
    @WrapOperation(
        method = "renderType",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/font/GlyphRenderTypes;select(Lnet/minecraft/client/gui/Font$DisplayMode;)Lnet/minecraft/client/renderer/rendertype/RenderType;")
    )
    private RenderType meowddingchroma$usePipeline(GlyphRenderTypes instance, Font.DisplayMode displayMode, Operation<RenderType> original) {
        var holder = FontPipelineHolder.getHolder(this);
        var pipeline = holder != null ? holder.meowddingchroma$getPipeline() : null;

        if (((Object) instance) instanceof FontPipelineHolder.FontPipelineCreator typeHolder && pipeline != null) {
            var rendertype = typeHolder.meowddingchroma$createType(pipeline, displayMode);
            if (rendertype != null) {
                return rendertype;
            }
        }
        return original.call(instance, displayMode);
    }
}
