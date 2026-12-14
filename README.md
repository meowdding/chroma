<h1 align="center">Minecraft Chroma</h1>

<div align="center">

![Version](https://img.shields.io/maven-metadata/v?metadataUrl=https%3A%2F%2Fmaven.teamresourceful.com%2Frepository%2Fmaven-public%2Fme%2Fowdding%2Fchroma%2Fmaven-metadata.xml&strategy=highestVersion&filter=4.*&style=for-the-badge&label=Version)

</div>

Allows you to render Components, `graphics.fill` & textures with each having their own colors, directions, speed, and Chroma width.

Also allows fully custom shaders on Components.

### Using the Library

```kotlin
repositories {
    maven("https://maven.teamresourceful.com/repository/maven-public/")
}

dependencies {
    // You can find the newest version at the top
    implementation("me.owdding:chroma:<chroma-version>") {
        capabilities { requireCapabilities("me.owdding:chroma-<minecraft-version>:<chroma-version>") }
    }
}
```

### Minecraft Versions

Currently, the only supported Minecraft Versions are `26.1 (26.1.x)`, `26.2`, `26.3`, and `26.4 (26.4.x)` with future (back)-ports planned.

### Documentation

#### `me.owdding.chroma.gradient.util.GradientShader` class

Parameters

- provider (`me.owdding.chroma.gradient.util.GradientProvider`): A list of colors, loaded through a functional interface.
- direction (`me.owdding.chroma.gradient.util.GradientDirection`): An enum with 8 directions, defaults to `RIGHT`.
- speed (`Int`): How fast the Gradient is, defaults to `1`.
- width (`Int`): How wide a singular color is, defaults to `1`.
- grayscale (`Boolean`): If the original should be rendered in grayscale, only used in Text & Textures, defaults to `false`.

#### `me.owdding.chroma.gradient.TextShader` interface

Used to create a fully custom shader that applies to text.

Implement this interface and supply a pipeline to achieve this.

#### Applying a TextShader on Components

Use these methods from `me.owdding.chroma.gradient.TextShaderKt`

- `Style.textShader()`: to get the Styles TextShader.
- `Style.withTextShader(TextShader?)`, `MutableComponent.withTextShader(shader: TextShader?)`: to set/remove a TextShader.
- `MutableComponent.textShader`: to get/set a TextShader.

#### `me.owdding.chroma.gradient.GradientFill` object

Use `graphics.animatedGradient` with `x`, `y`, `width`, `height`, and `GradientShader` (or params) to render a gradient fill in that area.

#### `me.owdding.chroma.gradient.TexturedGradient` object

Use `guiTexturedGradient` with `GradientShader` (or params) to get a `RenderPipeline` (26.3 and below) or a `GuiPipeline` (26.4 and above)
you can use in `graphics.blitSprite` and similar.

#### `me.owdding.chroma.gradient.PrideShader`

Provides an enum with predefined pride flag gradient colors.

#### `me.owdding.chroma.compat.placeholder`

Provides custom nodes to allow for parsing a `PrideShader` or `GradientShader` using [TextPlaceholderAPI](https://github.com/Patbox/TextPlaceholderAPI).

Then you just need to create your own TagParser, similar
to [here](https://github.com/meowdding/meowdding-lib/blob/master/src/main/kotlin/me/owdding/lib/rendering/text/serialization/TagComponentSerialization.kt).
(this might get supplied in the future if demand is needed)

#### (De)-Serialization using Codecs

Use the Codecs in `me.owdding.chroma.ChromaCodecs`

- `TEXT_SHADER_CODEC`: For (de)-serializing a TextShader instance.
- `STYLE_WITH_SHADER_CODEC`: For (de)-serializing a Style instance with TextShader attached.
- `COMPONENT_WITH_SHADER_CODEC`: For (de)-serializing a Component instance with TextShader attached.

For custom TextShaders you will need to implement `me.owdding.chroma.ChromaCodecEntrypoint` and add an entry to the fmj for the `me.owdding.chroma.codecs`
Entrypoint targeting your implementation.

````kotlin
public object CustomChromaCodecs : ChromaCodecEntrypoint {
    override fun registerTextShaderCodecs(idMapper: ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<out TextShader>>) {
        idMapper.put(CustomTextShader.ID, CustomTextShader.CODEC)
    }
}
````
