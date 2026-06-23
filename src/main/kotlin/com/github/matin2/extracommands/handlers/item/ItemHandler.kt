package com.github.matin2.extracommands.handlers.item

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack

abstract class ItemHandler(val namespace: String, open val enabled: Boolean = false) {
	
	abstract fun ids(): List<NamespacedKey>
	
	abstract fun getItem(id: String, amount: Int): ItemStack
	
	companion object {
		val handlers = [VanillaItemHandler, NexoItemHandler, ExecutableItemHandler, MythicItemHandler]
	}
}
