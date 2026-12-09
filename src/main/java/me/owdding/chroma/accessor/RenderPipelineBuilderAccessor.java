package me.owdding.chroma.accessor;

//? if >= 26.4
import net.minecraft.resources.Identifier;

public interface RenderPipelineBuilderAccessor {

    void meowddingchroma$define(String name, String value);

    //? if >= 26.4
    void meowddingchroma$withLocation(Identifier identifier);
}
