package me.matin.extracommands.commands

import io.th0rgal.oraxen.api.OraxenBlocks
import me.matin.core.libs.commandapi.CommandAPICommand
import me.matin.core.libs.commandapi.arguments.*
import me.matin.core.libs.commandapi.executors.CommandExecutor
import me.matin.extracommands.managers.DependencyManager
import me.matin.extracommands.managers.block.BlockManager
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World

object BlockCommand {

    private fun getVanillaIDs(): Array<String> =
        Material.entries.filter { it.isBlock && !it.isAir && !it.isLegacy }.map { it.name.lowercase() }.toTypedArray()

    private fun getOraxenIDs(): Array<String> =
        OraxenBlocks.getBlockIDs().map { it.lowercase() }.takeIf { DependencyManager.oraxen && it.isNotEmpty() }?.toTypedArray() ?: arrayOf("id")

    private fun vanillaCommand(): CommandAPICommand = CommandAPICommand("minecraft")
        .withArguments(
            TextArgument("material").replaceSuggestions(ArgumentSuggestions.strings { getVanillaIDs() }),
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

    private fun oraxenCommand(): CommandAPICommand = CommandAPICommand("oraxen")
        .withArguments(
            TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings { getOraxenIDs() }),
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

    private fun getSubCommands(): Array<CommandAPICommand> {
        val list = arrayListOf(vanillaCommand())
        if (DependencyManager.oraxen) list.add(oraxenCommand())
        return list.toTypedArray()
    }

    @JvmStatic
    fun command(): CommandAPICommand = CommandAPICommand("changeblock")
        .withAliases("block")
        .withFullDescription("Change a block at a location to another block with directions support.")
        .withPermission("me.matin.extracommands.block")
        .withSubcommands(*getSubCommands())
}
