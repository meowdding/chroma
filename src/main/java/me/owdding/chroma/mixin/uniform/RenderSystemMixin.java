package me.owdding.chroma.mixin.uniform;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import me.owdding.chroma.internals.MeowddingSystemTimeUniform;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RenderSystem.class)
public class RenderSystemMixin {

    @Inject(method = "bindDefaultUniforms", at = @At("TAIL"))
    private static void meowddingchroma$injectUniform(RenderPass renderPass, CallbackInfo ci) {
        renderPass.setUniform("MeowddingChromaUniform", MeowddingSystemTimeUniform.INSTANCE.getBuffer());
    }

}
