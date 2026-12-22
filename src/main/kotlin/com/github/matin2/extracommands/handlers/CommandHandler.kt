package com.github.matin2.extracommands.handlers

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.commands.dropitem.dropCommand
import com.github.matin2.extracommands.commands.modifyCommand
import com.github.matin2.extracommands.commands.placeblock.blockCommand
import com.github.matin2.extracommands.commands.totemCommand
import com.github.matin2.mcore.services.command.command

class CommandHandler(private val extraCommands: ExtraCommands) {
	
	fun register() {
		command.registerEnabled(extraCommands)
		extraCommands.logger.info("Commands got registered.")
	}
	
	fun unregister() {
		command.unregister(extraCommands)
		extraCommands.logger.info("Commands got unregistered.")
	}
	
	companion {
		
		val command = command("extracommands", "xc") {
			blockCommand()
			dropCommand()
			modifyCommand()
			totemCommand()
		}
	}
}
