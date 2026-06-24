package com.github.matin2.extracommands.handlers.item

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.NEXO
import com.github.matin2.mcore.managers.hook.HooksHandler
import com.github.matin2.mcore.managers.plugin.KotlinPlugin
import com.nexomc.nexo.api.NexoItems
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

data object NexoItemHandler : ItemHandler("nexo"), KoinComponent {
	
	private val hooksHandler: HooksHandler by inject()
	override val enabled by hooksHandler.bind(NEXO)
	
	override fun getKoin() = KotlinPlugin.getKoin<ExtraCommands>()
	
	override fun ids() = NexoItems.unexcludedItemNames().map { NamespacedKey(namespace, it.lowercase()) }
	
	override fun getItem(id: String, amount: Int) =
		if (NexoItems.exists(id)) NexoItems.itemFromId(id)!!.setAmount(amount).build()
		else ItemStack.empty()
}
