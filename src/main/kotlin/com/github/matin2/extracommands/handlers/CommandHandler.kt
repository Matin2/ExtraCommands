package com.github.matin2.extracommands.handlers

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.commands.BlockCommand
import com.github.matin2.extracommands.commands.DropCommand
import com.github.matin2.extracommands.commands.ModifyCommand
import com.github.matin2.extracommands.commands.TotemCommand
import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.kotlindsl.subcommand

class CommandHandler(private val extraCommands: ExtraCommands) {
	
	private val commands = [
		TotemCommand(extraCommands),
		BlockCommand(extraCommands),
		DropCommand(extraCommands),
		ModifyCommand(extraCommands)
	].map(ExtraCommand::command)
	
	private val mainCommand = subcommand("extracommands") {
		subcommands = commands
	}
	
	fun register() {
		commands.forEach { it.register(extraCommands) }
		mainCommand.register(extraCommands)
		extraCommands.componentLogger.info("Commands got registered.")
	}
	
	fun unregister() {
		commands.forEach { CommandAPI.unregister(it.name, true) }
		CommandAPI.unregister(mainCommand.name, true)
		extraCommands.componentLogger.info("Commands got unregistered.")
	}
}

interface ExtraCommand {
	
	fun command(): CommandAPICommand
}
