package com.github.matin2.extracommands.hooks.mythic

import com.github.matin2.extracommands.handlers.ItemHandler
import io.lumine.mythic.bukkit.MythicBukkit
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack

class MythicItemHandler : ItemHandler("mythic") {
	
	private val manager = MythicBukkit.inst().itemManager
	
	override fun ids() = manager.itemNames.map { NamespacedKey(namespace, it.lowercase()) }
	
	override fun getItem(id: String, amount: Int) =
		if (manager.itemNames.contains(id)) manager.getItemStack(id, amount)!!
		else ItemStack.empty()
}
