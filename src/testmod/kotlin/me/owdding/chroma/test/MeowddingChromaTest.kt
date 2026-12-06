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
import net.minecraft.ChatFormatting
import net.minecraft.client.Minecraft
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier

object MeowddingChromaTest : ClientModInitializer {
    override fun onInitializeClient() {
        HudElementRegistry.attachElementAfter(VanillaHudElements.SLEEP, id("chroma_test")) { graphics, _ ->
            val font = Minecraft.getInstance().font

            var y = 14

            mapOf(
                Component.literal("Lorem ipsum dolor sit amet, consetetur sadipscing elitr,") to PrideShader.RAINBOW.withDirectionAndSpeed(),
                Component.literal("sed diam nonumy eirmod tempor invidunt ut labore et dolore")
                    .withStyle(ChatFormatting.ITALIC) to PrideShader.BISEXUAL.withDirectionAndSpeed(DOWN, 4f),
                Component.literal("magna aliquyam erat, sed diam voluptua.")
                    .withStyle(ChatFormatting.BOLD) to PrideShader.ASEXUAL.withDirectionAndSpeed(GradientDirection.DOWN_RIGHT, 10f),
                Component.literal("At vero eos et accusam et justo duo dolores et ea rebum.")
                    .withStyle(ChatFormatting.STRIKETHROUGH) to PrideShader.TRANS.withDirectionAndSpeed(UP, 3f),
                Component.literal("Stet clita kasd gubergren, no sea takimata sanctus est Lorem ipsum dolor sit amet.")
                    .withStyle(ChatFormatting.UNDERLINE) to PrideShader.PANSEXUAL.withDirectionAndSpeed(LEFT, 2f),
                Component.literal("Lorem ipsum dolor sit amet, consetetur sadipscing elitr,")
                    .withStyle(ChatFormatting.OBFUSCATED) to PrideShader.LESBIAN.withDirectionAndSpeed(UP_RIGHT, 1f),
            ).entries.forEach { (str, shader) ->
                graphics.text(font, str.apply { textShader = shader.asTextShader() }, 10, y, -1)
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
                y += 21
            }

            y += 10

            val texture = Identifier.fromNamespaceAndPath("meowdding-chroma-testmod", "background")
            graphics.blitSprite(TexturedGradient.guiTexturedGradient(PrideShader.RAINBOW.withDirectionAndSpeed()), texture, 10, y, 30, 15)
        }
    }
}
