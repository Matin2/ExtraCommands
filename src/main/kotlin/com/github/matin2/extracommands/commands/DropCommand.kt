package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.handlers.ExtraCommand
import com.github.matin2.extracommands.handlers.item.ItemHandler
import com.github.matin2.libs.nbtapi.NBT
import com.github.matin2.libs.nbtapi.iface.ReadWriteNBT
import dev.jorel.commandapi.arguments.ArgumentSuggestions
import dev.jorel.commandapi.kotlindsl.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.future.future
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.World
import org.bukkit.block.BlockFace

@Suppress("UNCHECKED_CAST")
class DropCommand(private val scope: CoroutineScope) : ExtraCommand {
	
	override fun command() = subcommand("dropitem") {
		withAliases("drop")
		withFullDescription("Drop item(s) at a location with some extra features.")
		withPermission("extracommands.dropitem")
		namespacedKeyArgument("id") {
			replaceSuggestions(ArgumentSuggestions.stringCollectionAsync {
				scope.future {
					ItemHandler.handlers.filter { it.enabled }.flatMap { it.ids() }.map { it.asMinimalString() }
				}
			})
		}
		integerArgument("amount", 1)
		locationArgument("location", BLOCK_POSITION)
		worldArgument("world")
		multiLiteralArgument("relative", "north", "south", "east", "west", "up", "down", optional = true)
		nbtCompoundArgument<ReadWriteNBT>("nbt", optional = true)
		greedyStringArgument("optionals", true)
		anyExecutor { _, args ->
			val id: NamespacedKey by args
			val amount: Int by args
			val item = ItemHandler.handlers.find { it.enabled && it.namespace == id.namespace }
				?.getItem(id.key, amount)
				?.takeIf { it.isEmpty } ?: return@anyExecutor
			var location = args["location"] as Location
			location.world = args["world"] as World
			args.getOptionalByClass("nbt", ReadWriteNBT::class.java).ifPresent {
				NBT.modify(item) { it.mergeCompound(it) }
			}
			args.getOptionalByClass("relative", String::class.java).ifPresent {
				location = location.block.getRelative(BlockFace.valueOf(it.uppercase())).location
			}
			location.world.dropItemNaturally(location, item)
		}
	}
}
