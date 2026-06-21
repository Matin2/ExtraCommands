package com.github.matin2.extracommands.handlers.item

import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack

data object VanillaItemHandler : ItemHandler("minecraft", true) {
	
	override fun ids(): List<NamespacedKey> = RegistryAccess.registryAccess()
		.getRegistry(RegistryKey.ITEM)
		.keyStream().toList()
	
	override fun getItem(id: String, amount: Int) =
		Material.getMaterial(id.uppercase())?.let { ItemStack.of(it) } ?: ItemStack.empty()
}
