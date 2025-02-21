package me.matin.extracommands.commands

import me.matin.extracommands.managers.NexoBlock
import me.matin.extracommands.managers.VanillaBlock
import me.matin.extracommands.managers.direction
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import org.bukkit.Location
import org.bukkit.World

object BlockCommand {
	
	private fun vanillaCommand(): CommandAPICommand = CommandAPICommand("minecraft")
		.withArguments(
			TextArgument("material").replaceSuggestions(ArgumentSuggestions.strings {
				VanillaBlock.allIDs().toTypedArray().ifEmpty { arrayOf("id") }
			}),
			LocationArgument("location", LocationType.BLOCK_POSITION),
			WorldArgument("world")
		)
		.executes(CommandExecutor { _, args ->
			val material = args["material"] as String
			val location = args["location"] as Location
			val world = args["world"] as World
			location.world = world
			VanillaBlock.placeBlock(material, location, location.block.direction)
		})
	
	private fun nexoCommand(): CommandAPICommand = CommandAPICommand("nexo")
		.withArguments(
			TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings {
				NexoBlock.allIDs().toTypedArray().ifEmpty { arrayOf("id") }
			}),
			LocationArgument("location", LocationType.BLOCK_POSITION),
			WorldArgument("world")
		)
		.executes(CommandExecutor { _, args ->
			val id = args["id"] as String
			val location = args["location"] as Location
			val world = args["world"] as World
			location.world = world
			NexoBlock.placeBlock(id, location, location.block.direction)
		})
	
	private fun getSubCommands(): Array<CommandAPICommand> = buildList {
		add(vanillaCommand())
		if (NexoBlock.requirements()) add(nexoCommand())
	}.toTypedArray()
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("changeblock")
		.withAliases("block")
		.withFullDescription("Change a block at a location to another block with directions support.")
		.withPermission("me.matin.extracommands.block")
		.withSubcommands(*getSubCommands())
}
