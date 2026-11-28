package me.owdding.chroma.mixin.testmod;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin {
    @WrapMethod(method = "shouldShowName(Lnet/minecraft/world/entity/Avatar;D)Z")
    protected <AvatarlikeEntity extends Avatar & ClientAvatarEntity> boolean shouldShowName(
        AvatarlikeEntity entity,
        double distanceToCameraSq,
        Operation<Boolean> original) {
        return true;
    }

}
