package com.github.matin2.extracommands.handlers.item

import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack

val itemHandlers: MutableList<ItemHandler> = [VanillaItemHandler()]

abstract class ItemHandler(val namespace: String) {
	
	abstract fun ids(): List<NamespacedKey>
	
	abstract fun getItem(id: String, amount: Int): ItemStack
}
