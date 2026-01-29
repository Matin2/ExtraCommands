package me.matin.extracommands.hooks

import me.matin.extracommands.hooks.nexo.nexoBlockHandler
import me.matin.extracommands.managers.BlockHandler
import me.matin.extracommands.managers.ItemHandler
import me.matin.extracommands.managers.executableItemHandler
import me.matin.extracommands.managers.mythicItemHandler
import me.matin.extracommands.managers.nexoItemHandler
import me.matin.mcore.managers.hook.HooksHandler

class Hooks(val hooksHandler: HooksHandler) {
	
	fun init() {
		hooksHandler.observeHook("MCore")
		hooksHandler.observeHook("SCore")
		initNexo()
		initExecutableItems()
		initMythic()
		
	}
	
	private fun initNexo() = hooksHandler.observeHook(
		name = "Nexo",
		onEnable = {
			BlockHandler["nexo"] = nexoBlockHandler
			ItemHandler["nexo"] = nexoItemHandler
		},
		onDisable = {
			BlockHandler -= "nexo"
			ItemHandler -= "nexo"
		}
	) { it.pluginMeta.version == "1.4" }
	
	private fun initExecutableItems() = hooksHandler.observeHook(
		"ExecutableItems",
		onEnable = { ItemHandler["executableitems"] = executableItemHandler },
		onDisable = { ItemHandler -= "executableitems" }
	)
	
	private fun initMythic() = hooksHandler.observeHook(
		name = "MythicMobs",
		onEnable = { ItemHandler["mythic"] = mythicItemHandler },
		onDisable = { ItemHandler -= "mythic" }
	)
}