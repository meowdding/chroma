package me.owdding.chroma.compat.placeholder

import eu.pb4.placeholders.api.ParserContext
import eu.pb4.placeholders.api.node.TextNode
import eu.pb4.placeholders.api.node.parent.ParentNode
import eu.pb4.placeholders.api.parsers.tag.TextTag
import me.owdding.chroma.generated.EnumCodec
import me.owdding.chroma.gradient.util.GradientDirection
import me.owdding.chroma.gradient.util.GradientProvider
import me.owdding.chroma.gradient.util.GradientShader
import me.owdding.chroma.gradient.withTextShader
import net.minecraft.network.chat.Style
import net.minecraft.network.chat.TextColor
import kotlin.jvm.optionals.getOrNull

public class GradientNode(
    nodes: Array<TextNode>,
    public val provider: GradientProvider,
    public val direction: GradientDirection,
    public val speed: Float,
    public val width: Float,
) : ParentNode(*nodes) {
    override fun applyFormatting(style: Style, context: ParserContext): Style = style.withTextShader(GradientShader(provider, direction, speed, width))

    public companion object {
        public val tag: TextTag = TextTag.enclosing("gradient", "gradient") { node, data, _ ->
            val colors = mutableListOf<TextColor>()
            val direction = data.get(
                "dir",
                EnumCodec.forKCodec(GradientDirection.entries.toTypedArray())
            ).resultOrPartial().getOrNull() ?: GradientDirection.RIGHT
            val speed = data.get("speed", "1").toFloatOrNull() ?: 1f
            val width = data.get("width", "1").toFloatOrNull() ?: 1f

            while (true) {
                val current = data.getNext("0") ?: break
                val color = TextColor.parseColor(current).result().getOrNull() ?: continue
                colors.add(color)
            }

            val colorList = colors.map { it.value }.toList()
            GradientNode(node, { colorList }, direction, speed, width)
        }
    }
}
