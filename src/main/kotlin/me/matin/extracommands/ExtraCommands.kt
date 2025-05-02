package me.matin.extracommands

import me.matin.extracommands.hooks.ExecutableItemsHook
import me.matin.extracommands.hooks.MythicHook
import me.matin.extracommands.hooks.NexoHook
import me.matin.extracommands.managers.CommandManager
import me.matin.mcore.managers.hook.Hook
import me.matin.mcore.managers.hook.HooksManager
import org.bukkit.plugin.java.JavaPlugin

@Suppress("unused")
class ExtraCommands: JavaPlugin() {
	
	private val hooksManager = HooksManager(
		instance,
		Hook("MCore", true),
		Hook("SCore", false),
		NexoHook,
		MythicHook,
		ExecutableItemsHook
	)
	
	override fun onEnable() {
		instance = this
		hooksManager.manage()
		CommandManager.registerAll(this)
		logger.info("Plugin enabled.")
	}
	
	override fun onDisable() {
		CommandManager.unregisterAll(this)
		logger.info("Plugin disabled.")
	}
	
	companion object {
		
		lateinit var instance: ExtraCommands
			private set
	}
}
