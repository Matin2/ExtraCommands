package com.github.matin2.extracommands.commands

import com.github.matin2.extracommands.handlers.ItemHandler
import com.github.matin2.mcore.services.command.context.CommandRoot
import com.github.matin2.mcore.services.command.nested.argument.invoke
import com.mojang.brigadier.arguments.IntegerArgumentType
import com.mojang.brigadier.arguments.StringArgumentType
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.cancellable
import kotlinx.coroutines.flow.flatMapMerge
import org.bukkit.block.BlockFace


@Suppress("unused")
private enum class RelativeFace(val blockFace: BlockFace) {
	NORTH(BlockFace.NORTH),
	SOUTH(BlockFace.SOUTH),
	EAST(BlockFace.EAST),
	WEST(BlockFace.WEST),
	UP(BlockFace.UP),
	DOWN(BlockFace.DOWN)
}

fun CommandRoot.dropCommand() = ["dropitem", "drop"] {
	requires { realSender.hasPermission("extracommands.dropitem") }
	nested {
		val id = argument("id", ArgumentTypes.key()).suggests(Dispatchers.Default) {
			@OptIn(ExperimentalCoroutinesApi::class)
			ItemHandler.handlers.asFlow().flatMapMerge { it.ids().asFlow() }.cancellable().collect {
				suggest(it.asMinimalString())
			}
		}
		val amount = argument("amount", IntegerArgumentType.integer(1))
		val location = argument("location", ArgumentTypes.finePosition(true))
		val world = argument("world", ArgumentTypes.world())
		val relative = argument.optionalLiterals<RelativeFace>("relative")
		val optionals = argument.optional("optionals", StringArgumentType.greedyString())
		executes {
			val id = id()
			val item = ItemHandler.handlers.find { it.namespace == id.namespace() }
				?.getItem(id.value(), amount())
				?.takeUnless { it.isEmpty } ?: return@executes
			@Suppress("UnstableApiUsage") var location = location().toLocation(world())
			relative()?.let { location = location.block.getRelative(it.blockFace).location }
			location.world.dropItemNaturally(location, item)
		}
	}
}
