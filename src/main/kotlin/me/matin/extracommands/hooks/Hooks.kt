package me.matin.extracommands.hooks

import me.matin.extracommands.hooks.nexo.nexoBlockHandler
import me.matin.extracommands.managers.*
import me.matin.mcore.managers.hook.HooksHandler

class Hooks(hooksHandler: HooksHandler) {
	
	val nexo: Boolean by hooksHandler.observeHook(
		name = "Nexo",
		onEnable = {
			BlockHandler.handlers["nexo"] = nexoBlockHandler
			ItemHandler.handlers["nexo"] = nexoItemHandler
		}
	) { it.pluginMeta.version == "1.4" }
	
	val executableItems: Boolean by hooksHandler.observeHook(
		name = "ExecutableItems",
		onEnable = { ItemHandler.handlers["executableitems"] = executableItemHandler }
	)
	
	val mythic: Boolean by hooksHandler.observeHook(
		name = "MythicMobs",
		onEnable = { ItemHandler.handlers["mythic"] = mythicItemHandler }
	)
	
	init {
		hooksHandler.observeHook("MCore")
		hooksHandler.observeHook("SCore")
	}
}