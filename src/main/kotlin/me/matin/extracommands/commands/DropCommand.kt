package me.matin.extracommands.commands

import me.matin.extracommands.managers.ItemHandler
import me.matin.extracommands.managers.itemHandlers
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.nbtapi.NBT
import me.matin.mcore.libs.nbtapi.NBTContainer
import me.matin.mcore.libs.nbtapi.iface.ReadWriteNBT
import org.bukkit.Location
import org.bukkit.World
import org.bukkit.block.BlockFace
import org.bukkit.inventory.ItemStack
import java.util.concurrent.CompletableFuture

@Suppress("UNCHECKED_CAST")
object DropCommand {
	
	private val ItemHandler.dropCommand: CommandAPICommand
		get() = CommandAPICommand(name)
			.withArguments(
				StringArgument("id").replaceSuggestions(ArgumentSuggestions.stringCollectionAsync {
					CompletableFuture.supplyAsync { allIDs() }
				}),
				IntegerArgument("amount", 1),
				LocationArgument("location", LocationType.PRECISE_POSITION, true),
				WorldArgument("world"),
				MultiLiteralArgument("face", "north", "south", "east", "west", "up", "down").setOptional(true),
				NBTCompoundArgument<NBTContainer>("nbt").setOptional(true),
			).withArguments(dropCommandConfig().arguments)
			.executes(CommandExecutor { sender, args ->
				val item = dropCommandConfig().action(sender, args)
				val location = args["location"] as Location
				location.world = args["world"] as World
				val nbt = args["nbt"] as? ReadWriteNBT
				val face = args["face"] as? String ?: "SELF"
				val blockFace = runCatching { BlockFace.valueOf(face.uppercase()) }.getOrDefault(BlockFace.SELF)
				dropItem(item, nbt, location, blockFace)
			})
	
	private fun dropItem(item: ItemStack, nbt: ReadWriteNBT?, location: Location, face: BlockFace) {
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
