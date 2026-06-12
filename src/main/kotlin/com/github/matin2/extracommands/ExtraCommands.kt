package com.github.matin2.extracommands

import com.github.matin2.extracommands.handlers.CommandHandler
import com.github.matin2.extracommands.handlers.block.NexoBlockHandler
import com.github.matin2.extracommands.handlers.block.blockHandlers
import com.github.matin2.extracommands.handlers.item.ExecutableItemHandler
import com.github.matin2.extracommands.handlers.item.MythicItemHandler
import com.github.matin2.extracommands.handlers.item.NexoItemHandler
import com.github.matin2.extracommands.handlers.item.itemHandlers
import com.github.matin2.mcore.managers.hook.HooksHandler
import com.github.matin2.mcore.managers.plugin.KotlinPlugin
import org.koin.core.component.inject
import org.koin.dsl.module
import org.koin.dsl.onClose
import org.koin.plugin.module.dsl.single

class ExtraCommands : KotlinPlugin() {
	
	val hooksHandler: HooksHandler by inject()
	private val commandHandler: CommandHandler by inject()
	
	override fun onEnable() {
		enableKoin(module {
			single<CommandHandler>() onClose { it?.unregister() }
		})
		handleHooks()
		commandHandler.register()
		componentLogger.info("Plugin enabled.")
	}
	
	override fun onDisable() {
		super.onDisable()
		componentLogger.info("Plugin disabled.")
	}
	
	private fun handleHooks() {
		hooksHandler.handle("MCore", true) {
			requirement { it.pluginMeta.version == "1.3.0-dev" }
		}
		hooksHandler.handle("Nexo", false) {
			requirement { it.pluginMeta.version == "1.4" }
			onEnable {
				itemHandlers += NexoItemHandler()
				blockHandlers += NexoBlockHandler()
			}
			onDisable {
				itemHandlers.removeAll { it.namespace == "nexo" }
				blockHandlers.removeAll { it.namespace == "nexo" }
			}
		}
		hooksHandler.handle("ExecutableItems", false) {
			onEnable { itemHandlers += ExecutableItemHandler() }
			onDisable { itemHandlers.removeAll { it.namespace == "exeitems" } }
		}
		hooksHandler.handle("MythicMobs", false) {
			onEnable { itemHandlers += MythicItemHandler() }
			onDisable { itemHandlers.removeAll { it.namespace == "mythic" } }
		}
	}
}
