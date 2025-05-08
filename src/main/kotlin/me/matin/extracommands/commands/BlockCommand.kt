package me.matin.extracommands.commands

import me.matin.extracommands.managers.BlockHandler
import me.matin.extracommands.managers.blockHandlers
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import java.util.concurrent.CompletableFuture

object BlockCommand {
	
	private val BlockHandler.placeCommand: CommandAPICommand
		get() = CommandAPICommand(name)
			.withArguments(
				StringArgument("id").replaceSuggestions(ArgumentSuggestions.stringCollectionAsync {
					CompletableFuture.supplyAsync { allIDs() }
				}),
				LocationArgument("location", LocationType.BLOCK_POSITION),
				WorldArgument("world"),
			)
			.withArguments(placeCommandConfig().arguments)
			.executes(CommandExecutor(placeCommandConfig().action))
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("changeblock")
		.withAliases("block")
		.withFullDescription("Change a block at a location to another block with directions support.")
		.withPermission("me.matin.extracommands.block")
		.withSubcommands(*blockHandlers.map { it.placeCommand }.toTypedArray())
}
