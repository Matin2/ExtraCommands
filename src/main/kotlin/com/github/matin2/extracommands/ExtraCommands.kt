package com.github.matin2.extracommands

import com.github.matin2.extracommands.commands.dropitem.dropCommand
import com.github.matin2.extracommands.commands.modifyCommand
import com.github.matin2.extracommands.commands.placeblock.blockCommand
import com.github.matin2.extracommands.commands.totemCommand
import com.github.matin2.extracommands.hooks.CraftEngine
import com.github.matin2.extracommands.hooks.Mythic
import com.github.matin2.extracommands.hooks.PacketEvents
import com.github.matin2.extracommands.hooks.nexo.Nexo
import com.github.matin2.extracommands.hooks.ssomar.ExecutableItems
import com.github.matin2.mcore.services.command.command
import com.github.matin2.mcore.services.plugin.KotlinPlugin

class ExtraCommands : KotlinPlugin() {
	
	private fun enableHooks() {
		PacketEvents hookTo this
		CraftEngine hookTo this
		Mythic hookTo this
		ExecutableItems hookTo this
		Nexo hookTo this
	}
	
	override fun onEnabled() {
		enableHooks()
		command.registerEnabled(this)
		componentLogger.info("Plugin enabled.")
	}
	
	override fun onDisabled() {
		command.unregister(this)
		componentLogger.info("Plugin disabled.")
	}
	
	companion {
		
		val command = command("extracommands", "xc") {
			blockCommand()
			dropCommand()
			modifyCommand()
			totemCommand()
		}
	}
}
