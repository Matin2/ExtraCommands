package me.matin.extracommands.hooks

import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import me.matin.extracommands.hooks.nexo.nexoBlockHandler
import me.matin.extracommands.managers.BlockHandler
import me.matin.extracommands.managers.ItemHandler
import me.matin.extracommands.managers.executableItemHandler
import me.matin.extracommands.managers.mythicItemHandler
import me.matin.extracommands.managers.nexoItemHandler
import me.matin.mcore.managers.hook.HookStateFlow
import me.matin.mcore.managers.hook.HooksHandler

class Hooks(val hooksHandler: HooksHandler) {
	
	private typealias Collector = (Boolean) -> Unit
	
	suspend fun init() {
		hooksHandler.observeHook("MCore")
		hooksHandler.observeHook("SCore")
		val (nexo, nexoCollector) = initNexo()
		val (exeItems, exeItemsCollector) = initExecutableItems()
		val (mythic, mythicCollector) = initMythic()
		merge(
			nexo.map { true to it },
			exeItems.map { false to it },
			mythic.map { null to it }
		).collect { (hook, hooked) ->
			when (hook) {
				true -> nexoCollector(hooked)
				false -> exeItemsCollector(hooked)
				null -> mythicCollector(hooked)
			}
		}
	}
	
	private fun initNexo(): Pair<HookStateFlow, Collector> = hooksHandler.observeHook(
		name = "Nexo",
		requirements = { it.pluginMeta.version == "1.4" }
	).let { stateFlow ->
		stateFlow to {
			if (it) {
				BlockHandler["nexo"] = nexoBlockHandler
				ItemHandler["nexo"] = nexoItemHandler
			} else {
				BlockHandler -= "nexo"
				ItemHandler -= "nexo"
			}
		}
	}
	
	private fun initExecutableItems(): Pair<HookStateFlow, Collector> =
		hooksHandler.observeHook("ExecutableItems").let { stateFlow ->
			stateFlow to { hooked ->
				if (hooked) ItemHandler["executableitems"] = executableItemHandler
				else ItemHandler -= "executableitems"
			}
		}
	
	private fun initMythic(): Pair<HookStateFlow, Collector> = hooksHandler.observeHook("MythicMobs").let { stateFlow ->
		stateFlow to { hooked ->
			if (hooked) ItemHandler["mythic"] = mythicItemHandler
			else ItemHandler -= "mythic"
		}
	}
}