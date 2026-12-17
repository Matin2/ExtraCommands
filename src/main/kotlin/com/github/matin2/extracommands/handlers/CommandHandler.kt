package com.github.matin2.extracommands.handlers

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.commands.blockCommand
import com.github.matin2.extracommands.commands.dropCommand
import com.github.matin2.extracommands.commands.modifyCommand
import com.github.matin2.extracommands.commands.totemCommand
import com.github.matin2.extracommands.handlers.block.BlockHandler
import com.github.matin2.mcore.services.command.command
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async

class CommandHandler(private val extraCommands: ExtraCommands) {
	
	private val itemIds = extraCommands.async(Dispatchers.Default, LAZY) {
		ItemHandler.handlers.flatMap { it.ids() }.map { it.asMinimalString() }
	}
	
	private val blockIds = extraCommands.async(Dispatchers.Default, LAZY) {
		BlockHandler.handlers.flatMap { it.ids() }.map { it.asMinimalString() }
	}
	
	private val command = command(extraCommands.name.lowercase(), "xc") {
		blockCommand(blockIds)
		dropCommand(itemIds)
		modifyCommand()
		totemCommand()
	}
	
	fun register() {
		command.registerEnabled(extraCommands)
		itemIds.start()
		blockIds.start()
		extraCommands.logger.info("Commands got registered.")
	}
	
	fun unregister() {
		command.unregister(extraCommands)
		extraCommands.logger.info("Commands got unregistered.")
	}
}
