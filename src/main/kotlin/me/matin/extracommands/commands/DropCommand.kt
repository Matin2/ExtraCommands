package me.matin.extracommands.commands

import me.matin.extracommands.managers.extraItems
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.executors.CommandArguments
import me.matin.mcore.libs.nbtapi.NBT
import me.matin.mcore.libs.nbtapi.iface.ReadWriteNBT
import me.matin.mcore.methods.dropItem
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.BlockFace
import org.bukkit.inventory.ItemStack
import kotlin.jvm.optionals.getOrNull

@Suppress("UNCHECKED_CAST")
object DropCommand {
	
	fun commandExecute(item: ItemStack, args: CommandArguments) {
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
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("dropitem")
		.withAliases("drop")
		.withFullDescription("Drop item(s) at a location with some extra features.")
		.withPermission("me.matin.extracommands.drop")
		.withSubcommands(*extraItems.map { it.dropCommand() }.toTypedArray())
}
