package com.github.matin2.extracommands.hooks.craftengine

import com.github.matin2.extracommands.handlers.ItemHandler
import net.momirealms.craftengine.bukkit.api.CraftEngineItems
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack

class CraftEngineItemHandler : ItemHandler("craftengine") {
	
	override fun ids() = CraftEngineItems.loadedItems().keys.map { NamespacedKey(it.namespace, it.value) }
	
	override fun getItem(id: String, amount: Int) =
		CraftEngineItems.byId(id)?.buildBukkitItem()?.apply { setAmount(amount) } ?: ItemStack.empty()
}
