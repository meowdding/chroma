package me.owdding.chroma

import me.owdding.chroma.compat.iris.IrisCompatability
import net.fabricmc.api.ModInitializer
import net.fabricmc.loader.api.FabricLoader
import net.fabricmc.loader.api.ModContainer
import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory

public object MeowddingChroma : ModInitializer {
    public const val ID: String = "meowdding-chroma"
    public val CONTAINER: ModContainer = FabricLoader.getInstance().allMods.find { it.metadata.id == ID }!!
    public val VERSION: String = CONTAINER.metadata.version.toString()

    public val LOGGER: Logger = LoggerFactory.getLogger(ID)

    public fun id(string: String): Identifier = Identifier.fromNamespaceAndPath(ID, string)

    override fun onInitialize() {
        ChromaCodecs.init()
    }
}
