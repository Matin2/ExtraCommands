package me.matin.extracommands.managers

import me.matin.extracommands.commands.DropCommand.dropItem
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.commandapi.kotlindsl.getValue
import me.matin.mcore.libs.nbtapi.NBTContainer
import me.matin.mcore.libs.nbtapi.iface.ReadWriteNBT
import org.bukkit.Location
import org.bukkit.Material
import org.bukkit.World
import org.bukkit.block.BlockFace
import org.bukkit.inventory.ItemStack
import java.util.concurrent.CompletableFuture

val itemHandlers: MutableList<ItemHandler> = mutableListOf(VanillaItemHandler())

abstract class ItemHandler(val name: String) {
	
	abstract fun allIDs(): List<String>
	
	abstract fun getItem(id: String, amount: Int): ItemStack
	
	open fun dropCommandConfig() = CommandConfig { _, args ->
		val id: String by args
		val amount: Int by args
		getItem(id, amount)
	}
	
	val dropCommand: CommandAPICommand
		get() = CommandAPICommand(name)
			.withArguments(
				TextArgument("id").replaceSuggestions(ArgumentSuggestions.stringCollectionAsync {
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
				val location: Location by args
				location.world = args["world"] as World
				val nbt: ReadWriteNBT? by args
				val face: String? by args
				val blockFace =
					runCatching { BlockFace.valueOf(face?.uppercase() ?: "SELF") }.getOrDefault(BlockFace.SELF)
				dropItem(item, nbt, location, blockFace)
			})
}

class VanillaItemHandler: ItemHandler("minecraft") {
	
	override fun allIDs(): List<String> =
		Material.entries.filter { it.isItem && !it.isLegacy }.map { it.name.lowercase() }
	
	override fun getItem(id: String, amount: Int) =
		ItemStack(Material.getMaterial(id.uppercase()) ?: Material.AIR, amount)
}