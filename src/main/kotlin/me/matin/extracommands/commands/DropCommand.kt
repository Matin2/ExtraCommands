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
import me.matin.core.managers.DependencyManager
import me.matin.core.managers.item.ItemManager
import me.matin.extracommands.managers.ItemSearchManager
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.BlockFace
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*
import kotlin.collections.ArrayList

@Suppress("UNCHECKED_CAST")
object DropCommand {

    private val vanillaItems: Array<String> get() {
        val finalList = ArrayList<String>()
        Material.entries.filter { it.isItem && !it.isAir && !it.isLegacy }.forEach { finalList.add(it.name.lowercase()) }
        return finalList.toTypedArray()
    }

    private val oraxenItems: Array<String> get() {
        val finalList = ArrayList<String>()
        if (DependencyManager.isPluginInstalled("Oraxen"))
            OraxenItems.getNames().filterNotNull().forEach { finalList.add(it.lowercase()) }
        if (finalList.isEmpty()) finalList.add("id")
        return finalList.toTypedArray()
    }

    private val executableItems: Array<String> get() {
        val finalList = ArrayList<String>()
        if (DependencyManager.isPluginInstalled("ExecutableItems"))
            ExecutableItemsAPI.getExecutableItemsManager().executableItemIdsList.filterNotNull().forEach { finalList.add(it.lowercase()) }
        if (finalList.isEmpty()) finalList.add("id")
        return finalList.toTypedArray()
    }

    private val mythicItems: Array<String> get() {
        val finalList = ArrayList<String>()
        if (DependencyManager.isPluginInstalled("MythicMobs")) MythicBukkit.inst().use { inst ->
            inst.itemManager.itemNames.filterNotNull().forEach { finalList.add(it.lowercase()) }
        }
        if (finalList.isEmpty()) finalList.add("id")
        return finalList.toTypedArray()
    }

    private val vanillaCommand: CommandAPICommand = CommandAPICommand("minecraft")
        .withArguments(
            MultiLiteralArgument("material", *vanillaItems),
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

    private val oraxenCommand: CommandAPICommand = CommandAPICommand("oraxen")
        .withArguments(
            MultiLiteralArgument("id", *oraxenItems),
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

    private val executableItemsCommand: CommandAPICommand = CommandAPICommand("executableitems")
        .withArguments(
            MultiLiteralArgument("id", *executableItems),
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

    private val mythicMobsCommand: CommandAPICommand = CommandAPICommand("mythicmobs")
        .withArguments(
            MultiLiteralArgument("id", *mythicItems),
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
        val nbtItem = NBT.itemStackToNBT(item) ?: return
        nbtItem.mergeCompound(nbt)
        val newItem = NBT.itemStackFromNBT(nbtItem) ?: return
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
        if (face == BlockFace.SELF) ItemManager.drop(newItem, location)
        else ItemManager.drop(newItem, location, face)
    }

    private val subCommands: Array<CommandAPICommand> get() {
        val list = arrayListOf(vanillaCommand)
        if (DependencyManager.isPluginInstalled("Oraxen")) list.add(oraxenCommand)
        if (DependencyManager.isPluginInstalled("ExecutableItems")) list.add(executableItemsCommand)
        if (DependencyManager.isPluginInstalled("MythicMobs")) list.add(mythicMobsCommand)
        return list.toTypedArray()
    }

    @JvmStatic
    val command: CommandAPICommand = CommandAPICommand("dropitem")
        .withAliases("drop")
        .withFullDescription("Drop item(s) at a location with some extra features.")
        .withPermission("me.matin.extracommands.drop")
        .withSubcommands(*subCommands)
}
