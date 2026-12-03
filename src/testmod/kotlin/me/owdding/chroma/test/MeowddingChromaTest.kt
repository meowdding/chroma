package me.owdding.chroma.test

import me.owdding.chroma.GradientDirection
import me.owdding.chroma.GradientFill.animatedGradient
import me.owdding.chroma.MeowddingChroma.id
import me.owdding.chroma.PrideShader
import me.owdding.chroma.TexturedGradient
import me.owdding.chroma.textShader
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

object MeowddingChromaTest : ClientModInitializer {
    override fun onInitializeClient() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.SLEEP, id("chroma_test")) { graphics, _ ->
            val font = Minecraft.getInstance().font

            var y = 14

            mapOf(
                "Lorem ipsum dolor sit amet, consetetur sadipscing elitr," to PrideShader.RAINBOW.withDirectionAndSpeed(),
                "sed diam nonumy eirmod tempor invidunt ut labore et dolore" to PrideShader.BISEXUAL.withDirectionAndSpeed(DOWN, 4f),
                "magna aliquyam erat, sed diam voluptua." to PrideShader.ASEXUAL.withDirectionAndSpeed(DOWN_RIGHT, 10f),
            ).entries.forEach { (str, shader) ->
                graphics.text(font, Component.literal(str).apply { textShader = shader.asTextShader() }, 10, y, -1)
                y += font.lineHeight
            }

            y += 10

            PrideShader.entries.forEachIndexed { index, entry ->
                graphics.animatedGradient(
                    10,
                    y,
                    100,
                    20,
                    3f,
                    GradientDirection.entries[index % (GradientDirection.entries.size - 1)],
                    entry.getColors(),
                )
                y += 21
            }

            y += 10

            val texture = Identifier.fromNamespaceAndPath("meowdding-chroma-testmod", "background")
            graphics.blitSprite(TexturedGradient.guiTexturedGradient(PrideShader.RAINBOW.withDirectionAndSpeed()), texture, 10, y, 30, 15)
        }
    }
}
