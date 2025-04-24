package me.matin.extracommands.commands

import me.matin.extracommands.managers.CustomItems
import me.matin.extracommands.managers.customItems
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandArguments
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.commandapi.kotlindsl.getValue
import me.matin.mcore.libs.nbtapi.NBT
import me.matin.mcore.libs.nbtapi.NBTContainer
import me.matin.mcore.libs.nbtapi.iface.ReadWriteNBT
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.block.BlockFace
import org.bukkit.inventory.ItemStack

@Suppress("UNCHECKED_CAST")
object DropCommand {
	
	class Command(
		private val name: String,
		private val customItems: CustomItems,
		private vararg val optionalArguments: Argument<*>,
		private val item: (CommandArguments) -> ItemStack,
	) {
		
		val command: CommandAPICommand
			get() = CommandAPICommand(name)
				.withArguments(
					TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings {
						customItems.allIDs().toTypedArray().ifEmpty { arrayOf("id") }
					}),
					IntegerArgument("amount", 1),
					LocationArgument("location", LocationType.PRECISE_POSITION, true),
					WorldArgument("world"),
				).withOptionalArguments(
					MultiLiteralArgument("face", "north", "south", "east", "west", "up", "down", "none"),
					NBTCompoundArgument<NBTContainer>("nbt"),
				).withOptionalArguments(*optionalArguments)
				.executes(CommandExecutor { _, args ->
					val item = item(args)
					val location: Location by args
					location.world = args["world"] as World
					val nbt: ReadWriteNBT? by args
					val face: String? by args
					dropItem(item, nbt, location, getFace(face))
				})
	}
	
	private fun getFace(face: String?) = when (face) {
		"north" -> BlockFace.NORTH
		"south" -> BlockFace.SOUTH
		"east" -> BlockFace.EAST
		"west" -> BlockFace.WEST
		"up" -> BlockFace.UP
		"down" -> BlockFace.DOWN
		else -> BlockFace.SELF
	}
	
	fun dropItem(item: ItemStack, nbt: ReadWriteNBT?, location: Location, face: BlockFace) {
		if (item.isEmpty) return
		if (nbt != null) NBT.modify(item) { it.mergeCompound(nbt) }
		val dropLocation = if (face != BlockFace.SELF) location.block.getRelative(face).location else location
		location.world.dropItemNaturally(dropLocation, item)
	}
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("dropitem")
		.withAliases("drop")
		.withFullDescription("Drop item(s) at a location with some extra features.")
		.withPermission("me.matin.extracommands.drop")
		.withSubcommands(*customItems.map { it.dropCommand().command }.toTypedArray())
}
