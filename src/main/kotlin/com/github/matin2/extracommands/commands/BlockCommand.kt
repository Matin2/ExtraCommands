package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.handlers.block.BlockHandler
import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.arguments.ArgumentSuggestions
import dev.jorel.commandapi.kotlindsl.*
import kotlinx.coroutines.future.future
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.World

context(parentCommand: CommandAPICommand)
fun ExtraCommands.blockCommand() = parentCommand.subcommand("changeblock") {
	withAliases("block")
	withFullDescription("Change a block at a location to another block with directions support.")
	withPermission("extracommands.changeblock")
	namespacedKeyArgument("id") {
		replaceSuggestions(ArgumentSuggestions.stringCollectionAsync {
			future { BlockHandler.handlers.filter { it.enabled }.flatMap { it.ids() }.map { it.asMinimalString() } }
		})
	}
	locationArgument("location", BLOCK_POSITION)
	worldArgument("world")
	anyExecutor { _, args ->
		val id: NamespacedKey by args
		val location: Location by args
		location.world = args["world"] as World
		BlockHandler.handlers.find { it.enabled && it.namespace == id.namespace }?.placeBlock(id.key, location)
	}
}
