package com.github.matin2.extracommands

import com.github.matin2.extracommands.handlers.CommandHandler
import com.github.matin2.extracommands.handlers.block.NexoBlockHandler
import com.github.matin2.extracommands.handlers.item.ExecutableItemHandler
import com.github.matin2.extracommands.handlers.item.MythicItemHandler
import com.github.matin2.extracommands.handlers.item.NexoItemHandler
import com.github.matin2.libs.koin.core.component.inject
import com.github.matin2.libs.koin.dsl.module
import com.github.matin2.libs.koin.dsl.onClose
import com.github.matin2.mcore.managers.hook.HooksHandler
import com.github.matin2.mcore.managers.plugin.KotlinPlugin

class ExtraCommands : KotlinPlugin() {
	
	val hooksHandler: HooksHandler by inject()
	
	override fun onEnable() {
		enableKoin(module {
			single(createdAtStart = true) {
				CommandHandler(get()).apply(CommandHandler::register)
			} onClose { it?.unregister() }
		})
		handleHooks()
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
				NexoBlockHandler.enabled = true
				NexoItemHandler.enabled = true
			}
			onDisable {
				NexoBlockHandler.enabled = false
				NexoItemHandler.enabled = false
			}
		}
		hooksHandler.handle("ExecutableItems", false) {
			onEnable { ExecutableItemHandler.enabled = true }
			onDisable { ExecutableItemHandler.enabled = false }
		}
		hooksHandler.handle("MythicMobs", false) {
			onEnable { MythicItemHandler.enabled = true }
			onDisable { MythicItemHandler.enabled = false }
		}
	}
}
