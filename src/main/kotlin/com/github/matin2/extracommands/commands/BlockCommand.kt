package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.handlers.block.BlockHandler
import com.github.matin2.mcore.services.command.context.CommandRoot
import com.github.matin2.mcore.services.command.nested.argument.invoke
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import kotlinx.coroutines.Dispatchers

fun CommandRoot.blockCommand() = ["changeblock", "block"] {
	requires { realSender.hasPermission("extracommands.changeblock") }
	nested {
		val id = argument("id", ArgumentTypes.key()).suggests(Dispatchers.Default) {
			BlockHandler.handlers.flatMap { it.ids() }.forEach { suggest(it.asMinimalString()) }
		}
		val location = argument("location", ArgumentTypes.blockPosition())
		val world = argument("world", ArgumentTypes.world())
		executes {
			@Suppress("UnstableApiUsage") val location = location().toLocation(world())
			val id = id()
			BlockHandler.handlers.find { it.namespace == id.namespace() }?.placeBlock(id.value(), location)
		}
	}
}
