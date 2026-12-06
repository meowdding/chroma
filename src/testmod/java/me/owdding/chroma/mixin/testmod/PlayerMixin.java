package me.owdding.chroma.mixin.testmod;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.owdding.chroma.gradient.PrideShader;
import me.owdding.chroma.gradient.TextShaderKt;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
public abstract class PlayerMixin {

    @WrapMethod(method = "getDisplayName")
    public Component getDisplayName(Operation<Component> original) {
        var name = Component.empty();
        name.append("prefix ");
        name.append(original.call());
        name.append(" meow :3");
        TextShaderKt.setTextShader(name, PrideShader.BISEXUAL);
        return name;
    }


}
