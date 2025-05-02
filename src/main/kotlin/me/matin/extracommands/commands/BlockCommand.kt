package me.matin.extracommands.commands

import me.matin.extracommands.managers.blockHandlers
import me.matin.mcore.libs.commandapi.CommandAPICommand

object BlockCommand {
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("changeblock")
		.withAliases("block")
		.withFullDescription("Change a block at a location to another block with directions support.")
		.withPermission("me.matin.extracommands.block")
		.withSubcommands(*blockHandlers.map { it.placeCommand }.toTypedArray())
}
