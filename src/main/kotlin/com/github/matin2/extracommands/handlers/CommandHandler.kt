package com.github.matin2.extracommands.handlers

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.commands.blockCommand
import com.github.matin2.extracommands.commands.dropCommand
import com.github.matin2.extracommands.commands.modifyCommand
import com.github.matin2.extracommands.commands.totemCommand
import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.arguments.Argument
import dev.jorel.commandapi.arguments.ArgumentSuggestions
import dev.jorel.commandapi.arguments.CustomArgument
import dev.jorel.commandapi.arguments.CustomArgument.CustomArgumentException
import dev.jorel.commandapi.arguments.StringArgument
import dev.jorel.commandapi.kotlindsl.argument
import dev.jorel.commandapi.kotlindsl.commandAPICommand
import kotlin.enums.enumEntries

class CommandHandler(private val extraCommands: ExtraCommands) {
	
	init {
		commandAPICommand(extraCommands.name.lowercase(), extraCommands) {
			subcommands = [
				extraCommands.blockCommand(),
				extraCommands.dropCommand(),
				modifyCommand(),
				extraCommands.totemCommand(),
			]
		}
		extraCommands.componentLogger.info("Commands got registered.")
	}
	
	fun unregister() {
		CommandAPI.unregister(extraCommands.name.lowercase(), true)
		extraCommands.componentLogger.info("Commands got unregistered.")
	}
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
