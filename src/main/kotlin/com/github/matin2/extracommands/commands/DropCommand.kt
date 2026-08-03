package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.handlers.ItemHandler
import com.github.matin2.extracommands.utils.asyncStringCollection
import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.arguments.ArgumentSuggestions
import dev.jorel.commandapi.kotlindsl.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.World
import org.bukkit.block.BlockFace

context(parentCommand: CommandAPICommand)
fun ExtraCommands.dropCommand() = parentCommand.subcommand("dropitem") {
	withAliases("drop")
	withFullDescription("Drop item(s) at a location with some extra features.")
	withPermission("extracommands.dropitem")
	namespacedKeyArgument("id") {
		replaceSuggestions(ArgumentSuggestions.asyncStringCollection {
			@OptIn(ExperimentalCoroutinesApi::class)
			ItemHandler.handlers.asFlow()
				.flatMapMerge { it.ids().asFlow() }
				.map { it.asMinimalString() }
				.cancellable()
				.toList()
		})
	}
	integerArgument("amount", 1)
	locationArgument("location", PRECISE_POSITION, centerPosition = true)
	worldArgument("world")
	multiLiteralArgument("relative", "north", "south", "east", "west", "up", "down", optional = true)
//		nbtCompoundArgument<ReadWriteNBT>("nbt", optional = true)
	greedyStringArgument("optionals", true)
	anyExecutor { _, args ->
		val id: NamespacedKey by args
		val amount: Int by args
		val item = ItemHandler.handlers.find { it.namespace == id.namespace }
			?.getItem(id.key, amount)
			?.takeUnless { it.isEmpty } ?: return@anyExecutor
		var location = args["location"] as Location
		location.world = args["world"] as World
//			args.getOptionalByClass("nbt", ReadWriteNBT::class.java).ifPresent {
//				NBT.modify(item) { it.mergeCompound(it) }
//			}
		args.getOptionalByClass("relative", String::class.java).ifPresent {
			location = location.block.getRelative(BlockFace.valueOf(it.uppercase())).location
		}
		location.world.dropItemNaturally(location, item)
	}
}
