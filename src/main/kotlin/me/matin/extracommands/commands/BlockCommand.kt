package me.matin.extracommands.commands

import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.arguments.ArgumentSuggestions
import dev.jorel.commandapi.arguments.LocationType
import dev.jorel.commandapi.kotlindsl.*
import kotlinx.coroutines.async
import kotlinx.coroutines.future.asCompletableFuture
import me.matin.extracommands.dispatchers
import me.matin.extracommands.extraCommands
import me.matin.extracommands.managers.BlockHandler
import me.matin.extracommands.managers.ExtraCommand

class BlockCommand : ExtraCommand {
	
	private fun BlockHandler.placeCommand(name: String): CommandAPICommand = subcommand(name) {
		stringArgument("id") {
			replaceSuggestions(ArgumentSuggestions.stringCollectionAsync {
				extraCommands.async(dispatchers.async) { allIDs().toList() }.asCompletableFuture()
			})
		}
		locationArgument("location", LocationType.BLOCK_POSITION)
		worldArgument("world")
		arguments(*placeCommandConfig().arguments.toTypedArray())
		anyExecutor(placeCommandConfig().action)
	}
	
	override fun getCommand() = subcommand("changeblock") {
		aliases += "block"
		withFullDescription("Change a block at a location to another block with directions support.")
		withPermission("me.matin.extracommands.block")
		subcommands = BlockHandler.toList()
			.sortedBy { (_, handler) -> handler.priority }
			.map { (name, handler) -> handler.placeCommand(name) }
	}
}
