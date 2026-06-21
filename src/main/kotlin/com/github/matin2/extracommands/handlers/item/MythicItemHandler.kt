package com.github.matin2.extracommands.handlers.item

import io.lumine.mythic.bukkit.MythicBukkit
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack

data object MythicItemHandler : ItemHandler("mythic") {
	
	val manager = MythicBukkit.inst().itemManager!!
	
	override fun ids() = manager.itemNames.map { NamespacedKey(namespace, it.lowercase()) }
	
	override fun getItem(id: String, amount: Int) =
		if (manager.itemNames.contains(id)) manager.getItemStack(id, amount)!!
		else ItemStack.empty()
}
