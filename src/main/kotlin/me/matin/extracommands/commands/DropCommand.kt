package me.matin.extracommands.commands

import com.ssomar.score.api.executableitems.ExecutableItemsAPI
import io.lumine.mythic.bukkit.MythicBukkit
import io.th0rgal.oraxen.api.OraxenItems
import me.matin.core.libs.commandapi.CommandAPICommand
import me.matin.core.libs.commandapi.arguments.*
import me.matin.core.libs.commandapi.executors.CommandArguments
import me.matin.core.libs.commandapi.executors.CommandExecutor
import me.matin.core.libs.nbtapi.NBT
import me.matin.core.libs.nbtapi.NBTContainer
import me.matin.core.managers.item.ItemManager
import me.matin.extracommands.managers.DependencyManager
import me.matin.extracommands.managers.ItemSearchManager
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.BlockFace
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*

@Suppress("UNCHECKED_CAST")
object DropCommand {

    private fun getVanillaIDs(): Array<String> =
        Material.entries.filter { it.isItem && !it.isAir && !it.isLegacy }.map { it.name.lowercase() }.toTypedArray()

    private fun getOraxenIDs(): Array<String> =
        OraxenItems.getNames().map { it.lowercase() }.takeIf { DependencyManager.oraxen && it.isNotEmpty() }?.toTypedArray() ?: arrayOf("id")

    private fun getExecutableItemIDs(): Array<String> =
        ExecutableItemsAPI.getExecutableItemsManager().executableItemIdsList.filterNotNull().map { it.lowercase() }.takeIf { DependencyManager.executableItems && it.isNotEmpty() }?.toTypedArray() ?: arrayOf("id")

    private fun getMythicItemIDs(): Array<String> = MythicBukkit.inst().use { inst ->
        return inst.itemManager.itemNames.filterNotNull().map { it.lowercase() }.takeIf { DependencyManager.mythicMobs && it.isNotEmpty() }?.toTypedArray() ?: arrayOf("id")
    }

    private fun vanillaCommand(): CommandAPICommand = CommandAPICommand("minecraft")
        .withArguments(
            TextArgument("material").replaceSuggestions(ArgumentSuggestions.strings { getVanillaIDs() }),
            IntegerArgument("amount", 1),
            LocationArgument("location", LocationType.BLOCK_POSITION),
            WorldArgument("world"),
        )
        .withOptionalArguments(
            MultiLiteralArgument("face", "north", "south", "east", "west", "up", "down", "none"),
            NBTCompoundArgument<NBTContainer>("nbt")
        )
        .executes(CommandExecutor { _, args ->
            val item = ItemSearchManager.getVanillaItem(args["material"] as String, args["amount"] as Int)
            commandExecute(item, args)
        })

    private fun oraxenCommand(): CommandAPICommand = CommandAPICommand("oraxen")
        .withArguments(
            TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings { getOraxenIDs() }),
            IntegerArgument("amount", 1),
            LocationArgument("location", LocationType.BLOCK_POSITION),
            WorldArgument("world"),
        )
        .withOptionalArguments(
            MultiLiteralArgument("face", "north", "south", "east", "west", "up", "down", "none"),
            NBTCompoundArgument<NBTContainer>("nbt")
        )
        .executes(CommandExecutor { _, args ->
            val item = ItemSearchManager.getOraxenItem(args["id"] as String, args["amount"] as Int)
            commandExecute(item, args)
        })

    private fun executableItemsCommand(): CommandAPICommand = CommandAPICommand("executableitems")
        .withArguments(
            TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings { getExecutableItemIDs() }),
            IntegerArgument("amount", 1),
            LocationArgument("location", LocationType.BLOCK_POSITION),
            WorldArgument("world"),
        )
        .withOptionalArguments(
            MultiLiteralArgument("face", "north", "south", "east", "west", "up", "down", "none"),
            NBTCompoundArgument<NBTContainer>("nbt"),
            IntegerArgument("usage", -1),
            PlayerArgument("owner")
        )
        .executes(CommandExecutor { _, args ->
            val owner = args.getOptional("owner") as Optional<Player>
            var usage = args.getOptional("usage") as Optional<Int>
            if (usage.get() == -1) usage = Optional.empty()
            val item = ItemSearchManager.getExecutableItem(args["id"] as String, args["amount"] as Int, owner, usage)
            commandExecute(item, args)
        })

    private fun mythicMobsCommand(): CommandAPICommand = CommandAPICommand("mythicmobs")
        .withArguments(
            TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings { getMythicItemIDs() }),
            IntegerArgument("amount", 1),
            LocationArgument("location", LocationType.BLOCK_POSITION),
            WorldArgument("world"),
        )
        .withOptionalArguments(
            MultiLiteralArgument("face", "north", "south", "east", "west", "up", "down", "none"),
            NBTCompoundArgument<NBTContainer>("nbt")
        )
        .executes(CommandExecutor { _, args ->
            val item = ItemSearchManager.getMythicItem(args["id"] as String, args["amount"] as Int)
            commandExecute(item, args)
        })

    private fun commandExecute(item: ItemStack, args: CommandArguments) {
        if (item.isEmpty || item.type == Material.AIR || item.amount == 0) return
        val nbt = args.getOrDefault("nbt", NBTContainer()) as NBTContainer
        NBT.modify(item) { it.mergeCompound(nbt) }
        val location  = args["location"] as Location
        val world = args["world"] as World
        location.world = world
        val face = when (args.getOrDefault("face", "none") as String) {
            "north" -> BlockFace.NORTH
            "south" -> BlockFace.SOUTH
            "east" -> BlockFace.EAST
            "west" -> BlockFace.WEST
            "up" -> BlockFace.UP
            "down" -> BlockFace.DOWN
            else -> BlockFace.SELF
        }
        if (face == BlockFace.SELF) ItemManager.drop(item, location).also { return }
        ItemManager.drop(item, location, face)
    }

    private fun getSubCommands(): Array<CommandAPICommand> {
        val list = arrayListOf(vanillaCommand())
        if (DependencyManager.oraxen) list.add(oraxenCommand())
        if (DependencyManager.executableItems) list.add(executableItemsCommand())
        if (DependencyManager.mythicMobs) list.add(mythicMobsCommand())
        return list.toTypedArray()
    }

    @JvmStatic
    fun command(): CommandAPICommand = CommandAPICommand("dropitem")
        .withAliases("drop")
        .withFullDescription("Drop item(s) at a location with some extra features.")
        .withPermission("me.matin.extracommands.drop")
        .withSubcommands(*getSubCommands())
}
