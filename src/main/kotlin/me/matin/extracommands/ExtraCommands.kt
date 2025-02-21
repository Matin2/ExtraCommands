package me.matin.extracommands

import me.matin.extracommands.managers.CommandManager
import me.matin.mcore.managers.dependency.DependencyManager
import org.bukkit.plugin.java.JavaPlugin

@Suppress("unused")
class ExtraCommands: JavaPlugin() {
	
	override fun onEnable() {
		instance = this
		Dependencies.check()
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

object Dependencies: DependencyManager(ExtraCommands.instance) {
	
	val nexo by addDependency("Nexo", false)::available
	val mythicMobs by addDependency("MythicMobs", false)::available
	val executableItems get() = score && exeItems
	private val exeItems by addDependency("ExecutableItems", false)::available
	private val score by addDependency("SCore", false)::available
	
	fun check() {
		ExtraCommands.instance.logger.info("Checking for dependencies...")
		addDependency("MCore", true)
		manage()
		ExtraCommands.instance.logger.info("Checking dependencies completed.")
	}
}
