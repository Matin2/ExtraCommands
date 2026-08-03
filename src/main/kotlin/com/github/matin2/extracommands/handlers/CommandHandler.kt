package com.github.matin2.extracommands.handlers

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.commands.blockCommand
import com.github.matin2.extracommands.commands.dropCommand
import com.github.matin2.extracommands.commands.modifyCommand
import com.github.matin2.extracommands.commands.totemCommand
import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.kotlindsl.commandAPICommand

class CommandHandler(private val extraCommands: ExtraCommands) {
	
	init {
		commandAPICommand(extraCommands.name.lowercase(), extraCommands) {
			extraCommands.blockCommand()
			extraCommands.dropCommand()
			modifyCommand()
			extraCommands.totemCommand()
		}
		extraCommands.componentLogger.info("Commands got registered.")
	}
	
	fun unregister() {
		CommandAPI.unregister(extraCommands.name.lowercase(), true)
		extraCommands.componentLogger.info("Commands got unregistered.")
	}
}
