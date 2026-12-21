package com.github.matin2.extracommands.hooks.craftengine

import com.github.matin2.extracommands.handlers.ItemHandler
import net.kyori.adventure.key.Key
import net.momirealms.craftengine.bukkit.api.CraftEngineItems
import org.bukkit.inventory.ItemStack

class CraftEngineItemHandler : ItemHandler("craftengine") {
	
	override fun ids() = CraftEngineItems.loadedItems().keys.map { Key.key(it.namespace, it.value) }
	
	override fun getItem(id: String, amount: Int) =
		CraftEngineItems.byId(id)?.buildBukkitItem()?.apply { setAmount(amount) } ?: ItemStack.empty()
}
