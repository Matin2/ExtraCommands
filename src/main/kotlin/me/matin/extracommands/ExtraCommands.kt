package me.matin.extracommands

import me.matin.extracommands.hooks.Hooks
import me.matin.extracommands.managers.CommandManager
import me.matin.mcore.managers.plugin.KotlinPlugin

val extraCommands by KotlinPlugin.get<ExtraCommands>()

class ExtraCommands : KotlinPlugin() {
	
	lateinit var hooks: Hooks
	lateinit var commandManager: CommandManager
	
	override fun onEnable() {
		super.onEnable()
		hooks = Hooks(hooksHandler)
		commandManager = CommandManager(this)
		logger.info("Plugin enabled.")
	}
	
	override fun onDisable() {
		super.onDisable()
		commandManager.unregister()
		logger.info("Plugin disabled.")
	}
}
