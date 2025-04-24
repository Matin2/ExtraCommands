package me.matin.extracommands.commands

import me.matin.extracommands.managers.CustomBlocks
import me.matin.extracommands.managers.customBlocks
import me.matin.extracommands.managers.direction
import me.matin.mcore.libs.commandapi.CommandAPICommand
import me.matin.mcore.libs.commandapi.arguments.*
import me.matin.mcore.libs.commandapi.executors.CommandExecutor
import me.matin.mcore.libs.commandapi.kotlindsl.getValue
import org.bukkit.Location
import org.bukkit.World

object BlockCommand {
	
	class Command(
		private val name: String,
		private val customBlocks: CustomBlocks,
		private vararg val optionalArguments: Argument<*>,
	): CommandAPICommand(name) {
		
		val command: CommandAPICommand
			get() = CommandAPICommand(name)
				.withArguments(
					TextArgument("id").replaceSuggestions(ArgumentSuggestions.strings {
						customBlocks.allIDs().toTypedArray().ifEmpty { arrayOf("id") }
					}),
					LocationArgument("location", LocationType.BLOCK_POSITION),
					WorldArgument("world"),
				).withOptionalArguments(*optionalArguments)
				.executes(CommandExecutor { _, args ->
					val id: String by args
					val location: Location by args
					val world: World by args
					location.world = world
					customBlocks.placeBlock(id, location, location.block.direction)
				})
	}
	
	@JvmStatic
	fun command(): CommandAPICommand = CommandAPICommand("changeblock")
		.withAliases("block")
		.withFullDescription("Change a block at a location to another block with directions support.")
		.withPermission("me.matin.extracommands.block")
		.withSubcommands(*customBlocks.map { it.placeCommand().command }.toTypedArray())
}
