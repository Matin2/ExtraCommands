package com.github.matin2.extracommands.hooks

import com.github.matin2.extracommands.commands.dropitem.DropCommandArgs
import com.github.matin2.extracommands.commands.dropitem.ItemOwner
import com.github.matin2.mcore.services.command.nested.CommandNest
import com.github.matin2.mcore.services.command.nested.argument.invoke
import com.github.matin2.mcore.services.plugin.Hook
import com.github.matin2.mcore.utils.eventflow.sharedEventFlow
import io.papermc.paper.command.brigadier.argument.ArgumentTypes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import net.momirealms.craftengine.bukkit.api.CraftEngineItems
import net.momirealms.craftengine.bukkit.api.event.CraftEngineReloadEvent

object CraftEngine : Hook("CraftEngine"), ItemOwner {
	
	override val namespace = "craftengine"
	override var available = false
	private lateinit var itemIds: List<String>
	
	override fun CommandNest.dropItemCommand() {
		val id = argument("id", ArgumentTypes.key()).suggests { suggestAll(itemIds) }
		val args = DropCommandArgs()
		val owner = optionalArgument("owner", ArgumentTypes.player())
		executes {
			val id = id()
			val item = CraftEngineItems.byId(id.asString())?.run {
				owner()?.single()?.let { buildBukkitItem(it) } ?: buildBukkitItem()
			}?.apply { amount = args.amount() } ?: fail("Could not find a CraftEngine item with id: ${id.asString()}")
			args.location().run { world.dropItemNaturally(this, item) }
		}
	}
	
	override fun CoroutineScope.onEnabled() {
		launch(Dispatchers.Default) {
			var initial = true
			sharedEventFlow<CraftEngineReloadEvent>(owner).collect {
				@OptIn(ExperimentalStdlibApi::class) initial.onTrue { initial = false; available = true }
				itemIds = CraftEngineItems.loadedItems().keys.map { it.asMinimalString() }
			}
		}
		owner.componentLogger.logHookEnabled(name)
	}
	
	override fun onDisabled() {
		available = false
		itemIds = []
		owner.componentLogger.logHookDisabled(name)
	}
	
	override fun onMissing() = owner.componentLogger.logHookNotFound(name)
}
