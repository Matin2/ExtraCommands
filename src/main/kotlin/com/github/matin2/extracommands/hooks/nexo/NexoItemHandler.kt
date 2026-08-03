package com.github.matin2.extracommands.hooks.nexo

import com.github.matin2.extracommands.handlers.ItemHandler
import com.nexomc.nexo.api.NexoItems
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack

class NexoItemHandler : ItemHandler("nexo") {
	
	override fun ids() = NexoItems.unexcludedItemNames().map { NamespacedKey(namespace, it.lowercase()) }
	
	override fun getItem(id: String, amount: Int) =
		if (NexoItems.exists(id)) NexoItems.itemFromId(id)!!.setAmount(amount).build()
		else ItemStack.empty()
}
