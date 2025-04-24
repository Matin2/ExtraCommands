package me.matin.extracommands.hooks

import io.lumine.mythic.bukkit.MythicBukkit
import me.matin.extracommands.commands.DropCommand
import me.matin.extracommands.managers.CustomItems
import me.matin.extracommands.managers.customItems
import me.matin.mcore.libs.commandapi.kotlindsl.getValue
import me.matin.mcore.managers.hook.Hook
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

object MythicHook: Hook("MythicMobs", false) {
	
	override fun onFirstCheck() {
		if (!available) return
		customItems.addFirst(Items())
	}
	
	class Items: CustomItems {
		
		override fun allIDs(): List<String> =
			MythicBukkit.inst().itemManager.itemNames.filterNotNull().map { it.lowercase() }
		
		override fun dropCommand() = DropCommand.Command("mythicmobs", this) {
			val id: String by it
			val amount: Int by it
			MythicBukkit.inst().itemManager.run {
				if (itemNames.contains(id)) getItemStack(id, amount) else ItemStack(Material.AIR)
			}
		}
	}
}
