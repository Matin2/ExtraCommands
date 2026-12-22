package com.github.matin2.extracommands.commands.dropitem

import com.github.matin2.mcore.services.command.execution.CommandExecution
import com.github.matin2.mcore.services.command.nested.CommandNest
import com.github.matin2.mcore.services.command.nested.argument.NestedArgument
import com.github.matin2.mcore.services.command.nested.argument.OptionalLiteralsArgument
import com.github.matin2.mcore.services.command.nested.argument.invoke
import com.mojang.brigadier.arguments.IntegerArgumentType
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import io.papermc.paper.command.brigadier.argument.resolvers.FinePositionResolver
import org.bukkit.Location
import org.bukkit.World

data class DropCommandArgs(
	val amount: NestedArgument<Int>,
	private val position: NestedArgument<FinePositionResolver>,
	private val world: NestedArgument<World>,
	private val relative: OptionalLiteralsArgument<RelativeFace>
) {
	
	@Suppress("UnstableApiUsage")
	context(execution: CommandExecution)
	fun location(): Location {
		var location = position().toLocation(world())
		relative()?.takeUnless { it == SELF }?.let { location = location.block.getRelative(it.blockFace).location }
		return location
	}
	
	companion {
		
		context(nest: CommandNest)
		operator fun invoke() = DropCommandArgs(
			amount = nest.argument("amount", IntegerArgumentType.integer(1)),
			position = nest.argument("position", ArgumentTypes.finePosition(true)),
			world = nest.argument("world", ArgumentTypes.world()),
			relative = nest.optionalLiteralsArgument<RelativeFace>("relative")
		)
	}
}
