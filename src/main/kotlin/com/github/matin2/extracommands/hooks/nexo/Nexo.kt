package com.github.matin2.extracommands.hooks.nexo

import com.github.matin2.extracommands.commands.dropitem.DropCommandArgs
import com.github.matin2.extracommands.commands.dropitem.ItemOwner
import com.github.matin2.extracommands.hooks.logHookDisabled
import com.github.matin2.extracommands.hooks.logHookEnabled
import com.github.matin2.extracommands.hooks.logHookNotFound
import com.github.matin2.mcore.services.command.nested.CommandNest
import com.github.matin2.mcore.services.command.nested.argument.invoke
import com.github.matin2.mcore.services.plugin.Hook
import com.mojang.brigadier.arguments.StringArgumentType
import com.nexomc.nexo.api.NexoItems
import kotlinx.coroutines.CoroutineScope

object Nexo : Hook("Nexo"), ItemOwner {
	
	override val namespace = "nexo"
	override val available get() = hooked
	
	private lateinit var itemIds: List<String>
	
	val blockHandler by bind { NexoBlockHandler() }
	
	override fun CommandNest.dropItemCommand() {
		val id = argument("id", StringArgumentType.word()).suggests { suggestAll(itemIds) }
		val args = DropCommandArgs()
		executes {
			val id = id()
			val item = NexoItems.itemFromId(id)?.setAmount(args.amount())?.build()
				?: fail("Could not find a Nexo item with id: $id")
			args.location().run { world.dropItemNaturally(this, item) }
		}
	}
	
	override fun CoroutineScope.onEnabled() {
		itemIds = NexoItems.unexcludedItemNames().toList()
		owner.componentLogger.logHookEnabled(name)
	}
	
	override fun onDisabled() {
		itemIds = []
		owner.componentLogger.logHookDisabled(name)
	}
	
	override fun onMissing() = owner.componentLogger.logHookNotFound(name)
}
