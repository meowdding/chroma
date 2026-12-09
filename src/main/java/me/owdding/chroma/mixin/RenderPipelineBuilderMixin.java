package me.owdding.chroma.mixin;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import me.owdding.chroma.accessor.RenderPipelineBuilderAccessor;
import net.minecraft.client.renderer.ShaderDefines;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import java.util.Optional;

//? if >= 26.4 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PolygonMode;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import java.util.Collection;
import java.util.Map;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;//?}

@Mixin(RenderPipeline.Builder.class)
public class RenderPipelineBuilderMixin implements RenderPipelineBuilderAccessor {

    //? if >= 26.4 {
    @Unique
    private Identifier meowddingchroma$identifier;//?}

    @Shadow
    private Optional<ShaderDefines.Builder> definesBuilder;

    @Override
    public void meowddingchroma$define(String name, String value) {
        if (this.definesBuilder.isEmpty()) {
            this.definesBuilder = Optional.of(ShaderDefines.builder());
        }
        this.definesBuilder.get().define(name, value);
    }

    //? if >= 26.4 {
    @Override
    public void meowddingchroma$withLocation(Identifier identifier) {
        this.meowddingchroma$identifier = identifier;
    }

    @WrapOperation(
        method = "build",
        at = @At(
            value = "NEW",
            target = "(Lnet/minecraft/resources/Identifier;Ljava/util/Map;Lnet/minecraft/client/renderer/ShaderDefines;Ljava/util/Collection;[Lcom/mojang/renderpearl/api/pipeline/ColorTargetState;Lcom/mojang/renderpearl/api/pipeline/DepthStencilState;Lcom/mojang/renderpearl/api/pipeline/PolygonMode;Z[Lcom/mojang/renderpearl/api/vertex/VertexFormat;Lcom/mojang/renderpearl/api/pipeline/PrimitiveTopology;I)Lcom/mojang/blaze3d/pipeline/RenderPipeline;"
        )
    )
    public RenderPipeline meow(
        Identifier identifier,
        Map map,
        ShaderDefines shaderDefines,
        Collection collection,
        ColorTargetState[] colorTargetStates,
        DepthStencilState depthStencilState,
        PolygonMode polygonMode,
        boolean b,
        VertexFormat[] vertexFormats,
        PrimitiveTopology primitiveTopology,
        int i,
        Operation<RenderPipeline> original
    ) {
        return original.call(
            this.meowddingchroma$identifier == null ? identifier : meowddingchroma$identifier,
            map,
            shaderDefines,
            collection,
            colorTargetStates,
            depthStencilState,
            polygonMode,
            b,
            vertexFormats,
            primitiveTopology,
            i
        );
    }//?}
}
