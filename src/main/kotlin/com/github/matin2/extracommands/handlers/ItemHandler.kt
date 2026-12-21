package com.github.matin2.extracommands.handlers

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.hooks.craftengine.CraftEngine
import com.github.matin2.extracommands.hooks.mythic.Mythic
import com.github.matin2.extracommands.hooks.nexo.Nexo
import com.github.matin2.extracommands.hooks.ssomar.ExecutableItems
import com.github.matin2.mcore.services.koinOf
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import net.kyori.adventure.key.Key
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

abstract class ItemHandler(val namespace: String) {
	
	abstract fun ids(): List<Key>
	
	abstract fun getItem(id: String, amount: Int): ItemStack
	
	companion object : ItemHandler("minecraft"), KoinComponent {
		
		private val nexo by inject<Nexo>()
		private val mythic by inject<Mythic>()
		private val craftEngine by inject<CraftEngine>()
		private val executableItems by inject<ExecutableItems>()
		
		val handlers: List<ItemHandler>
			get() = buildList {
				add(this@Companion)
				if (nexo.hooked) add(nexo.itemHandler!!)
				if (mythic.hooked) add(mythic.itemHandler!!)
				if (craftEngine.hooked) add(craftEngine.itemHandler!!)
				if (executableItems.hooked) add(executableItems.itemHandler!!)
			}
		
		private val itemRegistry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ITEM)
		
		override fun ids(): List<NamespacedKey> =
			itemRegistry.keyStream().filter { it.namespace() == namespace }.toList()
		
		override fun getItem(id: String, amount: Int) =
			itemRegistry[Key.key(id)]?.createItemStack(amount) ?: ItemStack.empty()
		
		override fun getKoin() = koinOf<ExtraCommands>()
	}
}
