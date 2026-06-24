package com.github.matin2.extracommands.handlers.item

import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.extracommands.MYTHIC
import com.github.matin2.mcore.managers.hook.HooksHandler
import com.github.matin2.mcore.managers.plugin.KotlinPlugin
import io.lumine.mythic.bukkit.MythicBukkit
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

data object MythicItemHandler : ItemHandler("mythic"), KoinComponent {
	
	private val hooksHandler: HooksHandler by inject()
	private val manager by hooksHandler.bind(MYTHIC) { MythicBukkit.inst().itemManager }
	
	override val enabled get() = manager != null
	
	override fun getKoin() = KotlinPlugin.getKoin<ExtraCommands>()
	
	override fun ids() = manager!!.itemNames.map { NamespacedKey(namespace, it.lowercase()) }
	
	override fun getItem(id: String, amount: Int) =
		if (manager!!.itemNames.contains(id)) manager!!.getItemStack(id, amount)!!
		else ItemStack.empty()
}
