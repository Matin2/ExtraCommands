package com.github.matin2.extracommands

import com.github.matin2.extracommands.handlers.CommandHandler
import com.github.matin2.mcore.managers.plugin.KotlinPlugin
import org.koin.dsl.module
import org.koin.dsl.onClose

class ExtraCommands : KotlinPlugin() {
	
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
		hooksHandler.handle("Nexo") {
			requirement { it.pluginMeta.version.startsWith("1.24") }
		}
		hooksHandler.handle("PacketEvents")
		hooksHandler.handle("ExecutableItems")
		hooksHandler.handle("MythicMobs")
	}
	
	companion object {
		const val NAME = "ExtraCommands"
	}
}
