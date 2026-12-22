package com.github.matin2.extracommands.hooks.ssomar

import com.github.matin2.extracommands.commands.dropitem.DropCommandArgs
import com.github.matin2.extracommands.commands.dropitem.ItemOwner
import com.github.matin2.extracommands.hooks.logHookDisabled
import com.github.matin2.extracommands.hooks.logHookEnabled
import com.github.matin2.extracommands.hooks.logHookNotFound
import com.github.matin2.mcore.services.command.nested.CommandNest
import com.github.matin2.mcore.services.command.nested.argument.invoke
import com.github.matin2.mcore.services.plugin.Hook
import com.mojang.brigadier.arguments.StringArgumentType
import com.ssomar.score.api.executableitems.ExecutableItemsAPI
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import kotlinx.coroutines.CoroutineScope
import java.util.*
import kotlin.jvm.optionals.getOrElse

object ExecutableItems : Hook("ExecutableItems"), ItemOwner {
	
	override val namespace = "executableitems"
	override val available get() = hooked
	
	private lateinit var itemIds: List<String>
	
	override fun CommandNest.dropItemCommand() {
		val id = argument("id", StringArgumentType.word()).suggests { suggestAll(itemIds) }
		val args = DropCommandArgs()
		val owner = optionalArgument("owner", ArgumentTypes.player())
		executes {
			val id = id()
			ExecutableItemsAPI.getExecutableItemsManager().getExecutableItem(id).getOrElse {
				fail("Could not find an executable item with id: $id")
			}.dropItem(args.location(), args.amount(), Optional.ofNullable(owner()?.single()), emptyMap())
		}
	}
	
	override fun CoroutineScope.onEnabled() {
		itemIds = ExecutableItemsAPI.getExecutableItemsManager().executableItemIdsList
		owner.componentLogger.logHookEnabled(name)
	}
	
	override fun onDisabled() {
		itemIds = []
		owner.componentLogger.logHookDisabled(name)
	}
	
	override fun onMissing() = owner.componentLogger.logHookNotFound(name)
}
