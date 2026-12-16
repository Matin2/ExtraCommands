package com.github.matin2.extracommands

import com.github.matin2.extracommands.handlers.CommandHandler
import com.github.matin2.extracommands.hooks.hooksModule
import com.github.matin2.mcore.services.plugin.KotlinPlugin
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module

class ExtraCommands : KotlinPlugin() {
	
	override val koinConfig = koinConfiguration {
		modules(module {
			includes(hooksModule)
		})
	}
	
	private val commandHandler = CommandHandler(this)
	
	override fun onEnable() {
		super.onEnable()
		commandHandler.register()
		componentLogger.info("Plugin enabled.")
	}
	
	override fun onDisable() {
		super.onDisable()
		commandHandler.unregister()
		componentLogger.info("Plugin disabled.")
	}
}
