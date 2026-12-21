package com.github.matin2.extracommands

import com.github.matin2.extracommands.handlers.CommandHandler
import com.github.matin2.extracommands.hooks.PacketEvents
import com.github.matin2.extracommands.hooks.hooksModule
import com.github.matin2.mcore.services.plugin.KotlinPlugin
import org.koin.dsl.koinConfiguration
import org.koin.dsl.module

class ExtraCommands : KotlinPlugin() {
	
	override fun onKoinStartup() = koinConfiguration {
		modules(module {
			includes(hooksModule)
		})
	}
	
	private lateinit var commandHandler: CommandHandler
	
	override fun onEnabled() {
		PacketEvents hookTo this
		commandHandler = CommandHandler(this)
		commandHandler.register()
		componentLogger.info("Plugin enabled.")
	}
	
	override fun onDisabled() {
		commandHandler.unregister()
		componentLogger.info("Plugin disabled.")
	}
}
