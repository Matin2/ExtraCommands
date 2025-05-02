package me.matin.extracommands.commands

import me.matin.extracommands.managers.itemHandlers
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.nbtapi.NBT
import me.matin.mcore.libs.nbtapi.iface.ReadWriteNBT
import org.bukkit.Location
import org.bukkit.block.BlockFace
import org.bukkit.inventory.ItemStack

@Suppress("UNCHECKED_CAST")
object DropCommand {
	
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
		.withSubcommands(*itemHandlers.map { it.dropCommand }.toTypedArray())
}
