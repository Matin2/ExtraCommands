package com.github.matin2.extracommands.handlers

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.commands.BlockCommand
import com.github.matin2.extracommands.commands.DropCommand
import com.github.matin2.extracommands.commands.ModifyCommand
import com.github.matin2.extracommands.commands.TotemCommand
import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.arguments.Argument
import dev.jorel.commandapi.arguments.ArgumentSuggestions
import dev.jorel.commandapi.arguments.CustomArgument
import dev.jorel.commandapi.arguments.CustomArgument.CustomArgumentException
import dev.jorel.commandapi.arguments.StringArgument
import dev.jorel.commandapi.kotlindsl.argument
import dev.jorel.commandapi.kotlindsl.subcommand
import kotlin.enums.enumEntries

class CommandHandler(private val extraCommands: ExtraCommands) {
	
	private val commands = [
		TotemCommand(extraCommands.hooksHandler),
		BlockCommand(extraCommands),
		DropCommand(extraCommands),
		ModifyCommand()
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

inline fun <reified T : Enum<T>> CommandAPICommand.enumArgument(
	nodeName: String,
	optional: Boolean = false,
	block: Argument<*>.() -> Unit = {}
) = argument(CustomArgument<T, String>(StringArgument(nodeName)) { info ->
	runCatching { enumValueOf<T>(info.input().uppercase()) }.getOrElse { _ ->
		throw CustomArgumentException.fromString("Not a valid input. Valid inputs are: ${enumEntries<T>().map { it.name.lowercase() }}")
	}
}.setOptional(optional).replaceSuggestions(ArgumentSuggestions.stringCollection {
	enumEntries<T>().map { it.name.lowercase() }
}), block)
