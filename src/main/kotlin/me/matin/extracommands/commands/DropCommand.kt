package me.matin.extracommands.commands

import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.arguments.ArgumentSuggestions
import dev.jorel.commandapi.arguments.LocationType
import dev.jorel.commandapi.kotlindsl.*
import kotlinx.coroutines.async
import kotlinx.coroutines.future.asCompletableFuture
import me.matin.extracommands.dispatchers
import me.matin.extracommands.extraCommands
import me.matin.extracommands.managers.ExtraCommand
import me.matin.extracommands.managers.ItemHandler
import me.matin.mcore.libs.nbtapi.NBT
import me.matin.mcore.libs.nbtapi.NBTContainer
import me.matin.mcore.libs.nbtapi.iface.ReadWriteNBT
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.block.BlockFace
import org.bukkit.inventory.ItemStack

@Suppress("UNCHECKED_CAST")
class DropCommand : ExtraCommand {
	
	private fun ItemHandler.dropCommand(name: String): CommandAPICommand = subcommand(name) {
		stringArgument("id") {
			replaceSuggestions(ArgumentSuggestions.stringCollectionAsync {
				extraCommands.async(dispatchers.async) { allIDs().toList() }.asCompletableFuture()
			})
		}
		integerArgument("amount", 1)
		locationArgument("location", LocationType.PRECISE_POSITION, true)
		worldArgument("world")
		multiLiteralArgument("face", "north", "south", "east", "west", "up", "down", optional = true)
		nbtCompoundArgument<NBTContainer>("nbt", optional = true)
		withArguments(dropCommandConfig().arguments)
		anyExecutor { sender, args ->
			val item = dropCommandConfig().action(sender, args)
			val location: Location by args
			location.world = args["world"] as World
			val nbt: ReadWriteNBT? by args
			val face: String? by args
			val blockFace = BlockFace.valueOf(face?.uppercase() ?: "SELF")
			dropItem(item, nbt, location, blockFace)
		}
	}
	
	private fun dropItem(item: ItemStack, nbt: ReadWriteNBT?, location: Location, face: BlockFace) {
		if (item.isEmpty) return
		if (nbt != null) NBT.modify(item) { it.mergeCompound(nbt) }
		val dropLocation = if (face != BlockFace.SELF) location.block.getRelative(face).location else location
		location.world.dropItemNaturally(dropLocation, item)
	}
	
	override fun getCommand() = subcommand("dropitem") {
		aliases += "drop"
		withFullDescription("Drop item(s) at a location with some extra features.")
		withPermission("me.matin.extracommands.drop")
		subcommands = ItemHandler.toList()
			.sortedBy { (_, handler) -> handler.priority }
			.map { (name, handler) -> handler.dropCommand(name) }
	}
}
