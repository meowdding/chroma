package me.owdding.chroma.compat.placeholder

import eu.pb4.placeholders.api.ParserContext
import eu.pb4.placeholders.api.node.TextNode
import eu.pb4.placeholders.api.node.parent.ParentNode
import eu.pb4.placeholders.api.parsers.tag.TextTag
import me.owdding.chroma.generated.EnumCodec
import me.owdding.chroma.gradient.PrideShader
import me.owdding.chroma.gradient.util.GradientDirection
import me.owdding.chroma.gradient.withTextShader
import net.minecraft.network.chat.Style
import kotlin.jvm.optionals.getOrNull

public class PrideGradientNode(
    children: Array<out TextNode>,
    public val gradient: PrideShader,
    public val direction: GradientDirection,
    public val speed: Float,
    public val width: Float,
) : ParentNode(*children) {
    override fun applyFormatting(style: Style, context: ParserContext): Style = style.withTextShader(gradient.withParams(direction, speed, width))

    public companion object {
        public val prideTags: List<TextTag> = PrideShader.entries.map {
            TextTag.enclosing(it.name.lowercase(), "gradient") { node, data, _ ->
                val direction = data.get(
                    "dir",
                    EnumCodec.forKCodec(GradientDirection.entries.toTypedArray()),
                ).resultOrPartial().getOrNull() ?: GradientDirection.RIGHT
                val speed = data.get("speed", "1").toFloatOrNull() ?: 1f
                val width = data.get("width", "1").toFloatOrNull() ?: 1f
                PrideGradientNode(node, it, direction, speed, width)
            }
        }
    }
}
