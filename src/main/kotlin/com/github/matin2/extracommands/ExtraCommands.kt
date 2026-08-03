package com.github.matin2.extracommands

import com.github.matin2.extracommands.handlers.CommandHandler
import com.github.matin2.extracommands.hooks.hooksModule
import com.github.matin2.mcore.services.plugin.KotlinPlugin
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module
import org.koin.dsl.onClose

class ExtraCommands : KotlinPlugin() {
	
	override val koinConfig = koinConfiguration {
		modules(module {
			single(createdAtStart = true) { CommandHandler(get()) } onClose { it?.unregister() }
			includes(hooksModule)
		})
	}
	
	override fun onEnable() {
		super.onEnable()
		componentLogger.info("Plugin enabled.")
	}
	
	override fun onDisable() {
		super.onDisable()
		componentLogger.info("Plugin disabled.")
	}
}
