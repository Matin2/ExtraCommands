package me.matin.extracommands.hooks

import io.lumine.mythic.bukkit.MythicBukkit
import me.matin.extracommands.managers.ItemHandler
import me.matin.extracommands.managers.itemHandlers
import me.matin.mcore.managers.hook.Hook
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

object MythicHook: Hook("MythicMobs", false) {
	
	override fun onFirstCheck() {
		if (!available) return
		itemHandlers.addFirst(MythicItemHandler())
	}
}

class MythicItemHandler: ItemHandler("mythic") {
	
	override fun allIDs(): List<String> =
		MythicBukkit.inst().itemManager.itemNames.filterNotNull().map { it.lowercase() }
	
	override fun getItem(id: String, amount: Int) = MythicBukkit.inst().itemManager.run {
		if (itemNames.contains(id)) getItemStack(id, amount)!! else ItemStack(Material.AIR)
	}
}
