package me.owdding.chroma.test

import me.owdding.chroma.MeowddingChroma.id
import me.owdding.chroma.gradient.GradientCircle.gradientCircle
import me.owdding.chroma.gradient.GradientFill.animatedGradient
import me.owdding.chroma.gradient.PrideShader
import me.owdding.chroma.gradient.TexturedGradient
import me.owdding.chroma.gradient.util.GradientDirection
import me.owdding.chroma.gradient.util.GradientShader
import me.owdding.chroma.gradient.withTextShader
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.util.Mth
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object MeowddingChromaTest : ClientModInitializer {
    override fun onInitializeClient() {
        //~ if >= 26.4 'graphics, _' -> 'graphics'
        HudElementRegistry.attachElementAfter(VanillaHudElements.SLEEP, id("chroma_test")) { graphics ->
            val font = Minecraft.getInstance().font

            var y = 14

            mapOf(
                Component.literal("Lorem ipsum dolor sit amet, consetetur sadipscing elitr,") to PrideShader.RAINBOW.withParams(),
                Component.literal("sed diam nonumy eirmod tempor invidunt ut labore et dolore")
                    .withStyle(ChatFormatting.ITALIC) to PrideShader.BISEXUAL.withParams(DOWN, 4f),
                Component.literal("magna aliquyam erat, sed diam voluptua.")
                    .withStyle(ChatFormatting.BOLD) to PrideShader.ASEXUAL.withParams(DOWN_RIGHT, 10f),
                Component.literal("At vero eos et accusam et justo duo dolores et ea rebum.")
                    .withStyle(ChatFormatting.STRIKETHROUGH) to PrideShader.TRANS.withParams(UP, 3f),
                Component.literal("Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet.")
                    .withStyle(ChatFormatting.UNDERLINE) to PrideShader.PANSEXUAL.withParams(LEFT, 2f),
                Component.literal("äüpüß") to GradientShader(),
                Component.literal("Lorem ipsum dolor sit amet, consetetur sadipscing elitr")
                    .withStyle(ChatFormatting.OBFUSCATED) to PrideShader.LESBIAN.withParams(UP_RIGHT, 1f),
            ).entries.forEach { (str, shader) ->
                graphics.text(font, str.withTextShader(shader), 10, y, -1)
                y += font.lineHeight
            }

            y += 10

            PrideShader.entries.forEachIndexed { index, entry ->
                graphics.animatedGradient(
                    10,
                    y,
                    300,
                    20,
                    entry.getColors(),
                    GradientDirection.entries[index % (GradientDirection.entries.size - 1)],
                    2f,
                    index.toFloat().plus(1) * 0.33f,
                )
                graphics.gradientCircle(330, y + 10, 10, entry.shader())
                y += 21
            }

            y += 10

            val texture = Identifier.fromNamespaceAndPath("meowdding-chroma-testmod", "background")
            graphics.blitSprite(TexturedGradient.guiTexturedGradient(PrideShader.RAINBOW.withParams()), texture, 10, y, 30, 15)

            bounce(graphics)
        }
    }

    private fun bounce(graphics: GuiGraphicsExtractor) {
        val instance = Minecraft.getInstance()
        val font = instance.font

        val current = System.currentTimeMillis()
        val time = (current % 60000L) / 1000f

        val text = Component.literal("Bounce Bounce").withTextShader(PrideShader.RAINBOW)

        val maxX = (instance.window.guiScaledWidth - font.width(text)).toFloat()
        val maxY = (instance.window.guiScaledHeight - font.lineHeight).toFloat()

        val x = Mth.lerp(abs(sin(time * 0.5)).toFloat(), 0f, maxX).toInt()
        val y = Mth.lerp(abs(cos(time * 0.3)).toFloat(), 0f, maxY).toInt()

        graphics.text(font, text, x, y, -1)
    }
}
