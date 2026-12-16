package com.github.matin2.extracommands.handlers

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.commands.blockCommand
import com.github.matin2.extracommands.commands.dropCommand
import com.github.matin2.extracommands.commands.modifyCommand
import com.github.matin2.extracommands.commands.totemCommand
import com.github.matin2.mcore.services.command.command

class CommandHandler(private val extraCommands: ExtraCommands) {
	
	private val command = command(extraCommands.name.lowercase(), "xc") {
		blockCommand()
		dropCommand()
		modifyCommand()
		extraCommands.totemCommand()
	}
	
	init {
		command.registerEnabled(extraCommands)
		extraCommands.logger.info("Commands got registered.")
	}
	
	fun unregister() {
		command.unregister(extraCommands)
		extraCommands.logger.info("Commands got unregistered.")
	}
}
