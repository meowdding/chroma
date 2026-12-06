package me.owdding.chroma.mixin.uniform;

import me.owdding.chroma.internals.MeowddingSystemTimeUniform;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(
        method = "render",
        at = @At(
            value = "INVOKE",
            //? if >= 26.3
            target = "Lnet/minecraft/client/renderer/GlobalSettingsUniform;update(IIDJFILnet/minecraft/world/phys/Vec3;Z)V"
            //? else
            //target = "Lnet/minecraft/client/renderer/GlobalSettingsUniform;update(IIDJLnet/minecraft/client/DeltaTracker;ILnet/minecraft/world/phys/Vec3;Z)V"
        )
    )
    private void meowddingchroma$render(CallbackInfo ci) {
        MeowddingSystemTimeUniform.INSTANCE.update();
    }

    @Inject(method = "close", at = @At("TAIL"))
    private void meowddingchroma$close(CallbackInfo ci) {
        MeowddingSystemTimeUniform.INSTANCE.close();
    }
}
