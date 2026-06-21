package com.github.matin2.extracommands.handlers

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.commands.BlockCommand
import com.github.matin2.extracommands.commands.DropCommand
import com.github.matin2.extracommands.commands.ModifyCommand
import com.github.matin2.extracommands.commands.TotemCommand
import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.arguments.Argument
import dev.jorel.commandapi.arguments.CustomArgument
import dev.jorel.commandapi.arguments.MultiLiteralArgument
import dev.jorel.commandapi.kotlindsl.argument
import dev.jorel.commandapi.kotlindsl.subcommand
import kotlin.enums.enumEntries

class CommandHandler(private val extraCommands: ExtraCommands) {
	
	private val commands = [
		TotemCommand(),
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
) = CustomArgument<T, String>(
	MultiLiteralArgument(nodeName, *enumEntries<T>().map { it.name.lowercase() }.toTypedArray())
) { enumValueOf<T>(it.input().uppercase()) }.setOptional(optional).let { argument(it, block) }
