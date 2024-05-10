package me.matin.extracommands

import me.matin.core.managers.DependencyManager
import me.matin.extracommands.managers.CommandManager
import org.bukkit.plugin.java.JavaPlugin

@Suppress("unused")
class ExtraCommands : JavaPlugin() {

    companion object {
        @JvmStatic
        lateinit var plugin: ExtraCommands
    }

    override fun onEnable() {
        plugin = this
        DependencyManager.checkDepends(this)
        CommandManager.registerAll()
        logger.info("Plugin enabled.")
    }

    override fun onDisable() {
        logger.info("Plugin disabled.")
    }
}
