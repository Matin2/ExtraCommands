package me.matin.extracommands.managers

import dev.jorel.commandapi.CommandAPI
import dev.jorel.commandapi.CommandAPICommand
import dev.jorel.commandapi.arguments.Argument
import dev.jorel.commandapi.executors.CommandArguments
import dev.jorel.commandapi.kotlindsl.subcommand
import me.matin.extracommands.ExtraCommands
import me.matin.extracommands.commands.AnimationCommand
import me.matin.extracommands.commands.BlockCommand
import me.matin.extracommands.commands.DropCommand
import me.matin.extracommands.commands.ModifyCommand
import org.bukkit.command.CommandSender

class CommandManager(private val extraCommands: ExtraCommands) {
	
	private val commands = listOf(
		AnimationCommand(extraCommands.lifecycleScope),
		BlockCommand(extraCommands.lifecycleScope),
		DropCommand(extraCommands.lifecycleScope),
		ModifyCommand(extraCommands.lifecycleScope)
	).map { it.getCommand() }
	
	private val mainCommand = subcommand("extracommands") {
		withAliases("lockp", "lprotect")
		subcommands = commands
	}
	
	fun registerCommands() {
		extraCommands.logger.info("Registering commands...")
		mainCommand.register(mainCommand.name)
		commands.forEach { it.register(mainCommand.name) }
		extraCommands.logger.info("Commands got registered.")
	}
	
	fun unregisterCommands() {
		extraCommands.logger.info("Registering commands...")
		CommandAPI.unregister(mainCommand.name, true)
		commands.forEach { CommandAPI.unregister(it.name) }
		extraCommands.logger.info("Commands got registered.")
	}
}

interface ExtraCommand {
	
	fun getCommand(): CommandAPICommand
}

data class CommandConfig<T>(
	val arguments: MutableList<Argument<*>>,
	var action: (CommandSender, CommandArguments) -> T,
) {
	
	constructor(
		vararg arguments: Argument<*>,
		action: (CommandSender, CommandArguments) -> T,
	) : this(arguments.toMutableList(), action)
}