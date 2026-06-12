package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.handlers.ExtraCommand
import com.github.matin2.extracommands.handlers.block.blockHandlers
import dev.jorel.commandapi.arguments.ArgumentSuggestions
import dev.jorel.commandapi.kotlindsl.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.future.future
import org.bukkit.Location
import org.bukkit.NamespacedKey
import org.bukkit.World

class BlockCommand(private val scope: CoroutineScope) : ExtraCommand {
	
	override fun command() = subcommand("changeblock") {
		withAliases("block")
		withFullDescription("Change a block at a location to another block with directions support.")
		withPermission("extracommands.changeblock")
		namespacedKeyArgument("id") {
			replaceSuggestions(ArgumentSuggestions.stringCollectionAsync {
				scope.future { blockHandlers.flatMap { it.ids() }.map { it.asMinimalString() } }
			})
		}
		locationArgument("location", BLOCK_POSITION)
		worldArgument("world")
		anyExecutor { _, args ->
			val id: NamespacedKey by args
			val location: Location by args
			location.world = args["world"] as World
			blockHandlers.find { it.namespace == id.namespace }?.placeBlock(
				id = id.key,
				location = location,
				direction = blockHandlers.firstNotNullOfOrNull { it.direction(location.block) }
			)
		}
	}
}
