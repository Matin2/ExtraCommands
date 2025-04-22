package me.matin.extracommands.commands

import me.matin.extracommands.managers.extraBlocks
import me.matin.mcore.libs.commandapi.CommandAPICommand

object BlockCommand {
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("changeblock")
		.withAliases("block")
		.withFullDescription("Change a block at a location to another block with directions support.")
		.withPermission("me.matin.extracommands.block")
		.withSubcommands(*extraBlocks.map { it.placeCommand() }.toTypedArray())
}
