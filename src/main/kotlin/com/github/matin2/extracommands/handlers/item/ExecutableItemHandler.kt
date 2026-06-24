package com.github.matin2.extracommands.handlers.item

import com.github.matin2.extracommands.EXECUTABLE_ITEMS
import com.github.matin2.extracommands.ExtraCommands
import com.github.matin2.mcore.managers.hook.HooksHandler
import com.github.matin2.mcore.managers.plugin.KotlinPlugin
import com.ssomar.score.api.executableitems.ExecutableItemsAPI
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.*

data object ExecutableItemHandler : ItemHandler("exeitems"), KoinComponent {
	
	private val hooksHandler: HooksHandler by inject()
	private val manager by hooksHandler.bind(EXECUTABLE_ITEMS) {
		ExecutableItemsAPI.getExecutableItemsManager()
	}
	
	override val enabled get() = manager != null
	
	override fun getKoin() = KotlinPlugin.getKoin<ExtraCommands>()
	
	override fun ids() = manager!!.executableItemIdsList.map { NamespacedKey(namespace, it.lowercase()) }
	
	override fun getItem(id: String, amount: Int) =
		if (manager!!.isValidID(id)) manager!!.getExecutableItem(id).get().buildItem(amount, Optional.empty())!!
		else ItemStack.empty()
}
