package com.github.matin2.extracommands.handlers.item

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack

abstract class ItemHandler(val namespace: String, enabledByDefault: Boolean = false) {
	
	@Volatile
	var enabled = enabledByDefault
	
	abstract fun ids(): List<NamespacedKey>
	
	abstract fun getItem(id: String, amount: Int): ItemStack
	
	companion {
		val handlers = [VanillaItemHandler, NexoItemHandler, ExecutableItemHandler, MythicItemHandler]
	}
}
