package com.github.matin2.extracommands

import com.github.matin2.extracommands.handlers.CommandHandler
import com.github.matin2.extracommands.hooks.CraftEngine
import com.github.matin2.extracommands.hooks.Mythic
import com.github.matin2.extracommands.hooks.PacketEvents
import com.github.matin2.extracommands.hooks.nexo.Nexo
import com.github.matin2.extracommands.hooks.ssomar.ExecutableItems
import com.github.matin2.mcore.services.plugin.KotlinPlugin

class ExtraCommands : KotlinPlugin() {
	
	private lateinit var commandHandler: CommandHandler
	
	private fun enableHooks() {
		PacketEvents hookTo this
		CraftEngine hookTo this
		Mythic hookTo this
		ExecutableItems hookTo this
		Nexo hookTo this
	}
	
	override fun onEnabled() {
		enableHooks()
		commandHandler = CommandHandler(this)
		commandHandler.register()
		componentLogger.info("Plugin enabled.")
	}
	
	override fun onDisabled() {
		commandHandler.unregister()
		componentLogger.info("Plugin disabled.")
	}
}
