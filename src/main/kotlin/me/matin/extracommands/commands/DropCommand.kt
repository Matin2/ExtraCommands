package me.matin.extracommands.commands

import me.matin.extracommands.managers.ExecutableItem
import me.matin.extracommands.managers.MythicItem
import me.matin.extracommands.managers.NexoItem
import me.matin.extracommands.managers.VanillaItem
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandArguments
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.nbtapi.NBT
import me.matin.mcore.libs.nbtapi.NBTContainer
import me.matin.mcore.libs.nbtapi.iface.ReadWriteNBT
import me.matin.mcore.methods.dropItem
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.BlockFace
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.*
import kotlin.jvm.optionals.getOrNull

@Suppress("UNCHECKED_CAST")
object DropCommand {
	
	private fun vanillaCommand(): CommandAPICommand = CommandAPICommand("minecraft")
		.withArguments(
			TextArgument("material").replaceSuggestions(ArgumentSuggestions.strings {
				VanillaItem.allIDs().toTypedArray().ifEmpty { arrayOf("id") }
			}),
			IntegerArgument("amount", 1),
			LocationArgument("location", LocationType.BLOCK_POSITION),
			WorldArgument("world"),
		)
		.withOptionalArguments(
			MultiLiteralArgument("face", "north", "south", "east", "west", "up", "down", "none"),
			NBTCompoundArgument<NBTContainer>("nbt")
		)
		.executes(CommandExecutor { _, args ->
			val item = VanillaItem.getItem(args["material"] as String, args["amount"] as Int)
			commandExecute(item, args)
		})
	
	private fun nexoCommand(): CommandAPICommand = CommandAPICommand("oraxen")
		.withArguments(
			TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings {
				NexoItem.allIDs().toTypedArray().ifEmpty { arrayOf("id") }
			}),
			IntegerArgument("amount", 1),
			LocationArgument("location", LocationType.BLOCK_POSITION),
			WorldArgument("world"),
		)
		.withOptionalArguments(
			MultiLiteralArgument("face", "north", "south", "east", "west", "up", "down", "none"),
			NBTCompoundArgument<NBTContainer>("nbt")
		)
		.executes(CommandExecutor { _, args ->
			val item = NexoItem.getItem(args["id"] as String, args["amount"] as Int)
			commandExecute(item, args)
		})
	

	private fun executableItemsCommand(): CommandAPICommand = CommandAPICommand("executableitems")
		.withArguments(
			TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings {
				ExecutableItem.allIDs().toTypedArray().ifEmpty { arrayOf("id") }
			}),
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
			val item = ExecutableItem.getItem(args["id"] as String, args["amount"] as Int, owner, usage)
			commandExecute(item, args)
		})

	private fun mythicMobsCommand(): CommandAPICommand = CommandAPICommand("mythicmobs")
		.withArguments(
			TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings {
				MythicItem.allIDs().toTypedArray().ifEmpty { arrayOf("id") }
			}),
			IntegerArgument("amount", 1),
			LocationArgument("location", LocationType.BLOCK_POSITION),
			WorldArgument("world"),
		)
		.withOptionalArguments(
			MultiLiteralArgument("face", "north", "south", "east", "west", "up", "down", "none"),
			NBTCompoundArgument<ReadWriteNBT>("nbt")
		)
		.executes(CommandExecutor { _, args ->
			val item = MythicItem.getItem(args["id"] as String, args["amount"] as Int)
			commandExecute(item, args)
		})

	private fun commandExecute(item: ItemStack, args: CommandArguments) {
		if (item.isEmpty || item.type == Material.AIR || item.amount == 0) return
		val nbt = args.getOptional("nbt").getOrNull() as? ReadWriteNBT
		if (nbt != null) NBT.modify(item) { it.mergeCompound(nbt) }
		val location = args["location"] as Location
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
		if (face == BlockFace.SELF) dropItem(item, location).also { return }
		dropItem(item, location, face)
	}
	
	private fun getSubCommands(): Array<CommandAPICommand> = buildList {
		add(vanillaCommand())
		if (NexoItem.requirements()) add(nexoCommand())
		if (ExecutableItem.requirements()) add(executableItemsCommand())
		if (MythicItem.requirements()) add(mythicMobsCommand())
	}.toTypedArray()
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("dropitem")
		.withAliases("drop")
		.withFullDescription("Drop item(s) at a location with some extra features.")
		.withPermission("me.matin.extracommands.drop")
		.withSubcommands(*getSubCommands())
}
