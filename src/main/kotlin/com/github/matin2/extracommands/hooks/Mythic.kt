package com.github.matin2.extracommands.hooks

import com.github.matin2.extracommands.commands.dropitem.DropCommandArgs
import com.github.matin2.extracommands.commands.dropitem.ItemOwner
import com.github.matin2.mcore.services.command.nested.CommandNest
import com.github.matin2.mcore.services.command.nested.argument.invoke
import com.github.matin2.mcore.services.plugin.Hook
import com.mojang.brigadier.arguments.StringArgumentType
import io.lumine.mythic.bukkit.MythicBukkit
import kotlinx.coroutines.CoroutineScope

object Mythic : Hook("MythicMobs"), ItemOwner {
	
	override val namespace = "mythic"
	override val available get() = hooked
	
	private lateinit var itemIds: Collection<String>
	
	override fun CommandNest.dropItemCommand() {
		val id = argument("id", StringArgumentType.word()).suggests { suggestAll(itemIds) }
		val args = DropCommandArgs()
		executes {
			val id = id()
			val item = MythicBukkit.inst().itemManager.getItemStack(id, args.amount())
				?: fail("Could not find a mythic item with id: $id")
			args.location().run { world.dropItemNaturally(this, item) }
		}
	}
	
	override fun CoroutineScope.onEnabled() {
		itemIds = MythicBukkit.inst().itemManager.itemNames
		owner.componentLogger.logHookEnabled(name)
	}
	
	override fun onDisabled() {
		itemIds = []
		owner.componentLogger.logHookDisabled(name)
	}
	
	override fun onMissing() = owner.componentLogger.logHookNotFound(name)
}
