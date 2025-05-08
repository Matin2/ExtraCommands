package me.matin.extracommands.managers

import org.bukkit.Material
import org.bukkit.inventory.ItemStack

val itemHandlers: MutableList<ItemHandler> = mutableListOf(VanillaItemHandler())

abstract class ItemHandler(val name: String) {
	
	abstract fun allIDs(): List<String>
	
	abstract fun getItem(id: String, amount: Int): ItemStack
	
	open fun dropCommandConfig() = CommandConfig { _, args ->
		val id = args["id"] as String
		val amount = args["amount"] as Int
		getItem(id, amount)
	}
}

class VanillaItemHandler: ItemHandler("minecraft") {
	
	override fun allIDs(): List<String> =
		Material.entries.filter { it.isItem && !it.isLegacy }.map { it.name.lowercase() }
	
	override fun getItem(id: String, amount: Int) =
		ItemStack(Material.getMaterial(id.uppercase()) ?: Material.AIR, amount)
}