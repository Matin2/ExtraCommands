package com.github.matin2.extracommands.handlers.item

import com.ssomar.score.api.executableitems.ExecutableItemsAPI
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import java.util.*

data object ExecutableItemHandler : ItemHandler("exeitems") {
	
	private val manager = ExecutableItemsAPI.getExecutableItemsManager()!!
	
	override fun ids() = manager.executableItemIdsList.map { NamespacedKey(namespace, it.lowercase()) }
	
	override fun getItem(id: String, amount: Int) =
		if (manager.isValidID(id)) manager.getExecutableItem(id).get().buildItem(amount, Optional.empty())!!
		else ItemStack.empty()
}
