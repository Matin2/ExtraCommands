package me.matin.extracommands.commands

import io.th0rgal.oraxen.api.OraxenBlocks
import me.matin.core.libs.commandapi.CommandAPICommand
import me.matin.core.libs.commandapi.arguments.*
import me.matin.core.libs.commandapi.executors.CommandExecutor
import me.matin.core.managers.DependencyManager
import me.matin.extracommands.managers.block.BlockManager
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World

object BlockCommand {

    private val vanillaBlocks: Array<String> get() {
        val finalList = ArrayList<String>()
        Material.entries.filter { it.isBlock }.forEach { finalList.add(it.name.lowercase()) }
        return finalList.toTypedArray()
    }

    private val oraxenBlocks: Array<String> get() {
        val finalList = ArrayList<String>()
        if (DependencyManager.isPluginInstalled("Oraxen"))
            OraxenBlocks.getBlockIDs().filterNotNull().forEach { finalList.add(it.lowercase()) }
        if (finalList.isEmpty()) finalList.add("id")
        return finalList.toTypedArray()
    }

    private val vanillaCommand: CommandAPICommand = CommandAPICommand("minecraft")
        .withArguments(
            MultiLiteralArgument("material", *vanillaBlocks),
            LocationArgument("location", LocationType.BLOCK_POSITION),
            WorldArgument("world")
        )
        .executes(CommandExecutor { _, args ->
            val material = args["material"] as String
            val location = args["location"] as Location
            val world = args["world"] as World
            location.world = world
            BlockManager.changeVanilla(material, location)
        })

    private val oraxenCommand: CommandAPICommand = CommandAPICommand("oraxen")
        .withArguments(
            MultiLiteralArgument("id", *oraxenBlocks),
            LocationArgument("location", LocationType.BLOCK_POSITION),
            WorldArgument("world")
        )
        .executes(CommandExecutor { _, args ->
            val id = args["id"] as String
            val location = args["location"] as Location
            val world = args["world"] as World
            location.world = world
            BlockManager.changeOraxen(id, location)
        })

    private val subCommands: Array<CommandAPICommand> get() {
        val list = arrayListOf(vanillaCommand)
        if (DependencyManager.isPluginInstalled("Oraxen")) list.add(oraxenCommand)
        return list.toTypedArray()
    }

    @JvmStatic
    val command: CommandAPICommand = CommandAPICommand("changeblock")
        .withAliases("block")
        .withFullDescription("Change a block at a location to another block with directions support.")
        .withPermission("me.matin.extracommands.block")
        .withSubcommands(*subCommands)
}
