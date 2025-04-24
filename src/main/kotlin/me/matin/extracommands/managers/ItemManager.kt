package me.matin.extracommands.managers

import me.matin.extracommands.commands.DropCommand
import me.matin.mcore.libs.commandapi.kotlindsl.getValue
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

val customItems: MutableList<CustomItems> = mutableListOf(VanillaItem())

interface CustomItems {
	
	fun allIDs(): List<String>
	
	fun dropCommand(): DropCommand.Command
}

class VanillaItem: CustomItems {
	
	override fun allIDs(): List<String> =
		Material.entries.filter { it.isItem && !it.isLegacy }.map { it.name.lowercase() }
	
	override fun dropCommand() = DropCommand.Command("minecraft", this) {
		val id: String by it
		val amount: Int by it
		ItemStack(Material.getMaterial(id.uppercase()) ?: Material.AIR, amount)
	}
}