package me.matin.extracommands

import kotlinx.coroutines.launch
import me.matin.extracommands.hooks.Hooks
import me.matin.extracommands.managers.CommandManager
import me.matin.mcore.managers.plugin.KotlinPlugin

lateinit var extraCommands: ExtraCommands private set
inline val dispatchers get() = extraCommands.dispatchers

class ExtraCommands : KotlinPlugin() {
	
	lateinit var hooks: Hooks
	lateinit var commandManager: CommandManager
	
	override fun onEnable() {
		extraCommands = this
		super.onEnable()
		hooks = Hooks(hooksHandler).apply { launch(dispatchers.async) { init() } }
		commandManager = CommandManager(this).apply(CommandManager::registerCommands)
		logger.info("Plugin enabled.")
	}
	
	override fun onDisable() {
		super.onDisable()
		commandManager.unregisterCommands()
		logger.info("Plugin disabled.")
	}
}
